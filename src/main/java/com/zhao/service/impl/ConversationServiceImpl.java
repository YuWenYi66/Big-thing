package com.zhao.service.impl;

import com.zhao.mapper.ArticleMapper;
import com.zhao.mapper.ConversationMapper;
import com.zhao.pojo.Article;
import com.zhao.pojo.Conversation;
import com.zhao.untils.AiUtil;
import com.zhao.untils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * AI对话 Service 实现
 */
@Slf4j
@Service
public class ConversationServiceImpl implements ConversationService {

    @Autowired
    private ConversationMapper conversationMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private AiUtil aiUtil;

    // 文章内容截取最大长度（避免超出AI token限制）
    private static final int MAX_ARTICLE_CONTENT_LENGTH = 3000;
    // 历史对话最大保留轮数
    private static final int MAX_HISTORY_TURNS = 10;

    /**
     * 开始新对话（立即生成AI回答）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Conversation startConversation(Integer articleId, String question) {
        // 1. 校验文章是否存在
        Article article = articleMapper.detail(articleId);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }

        // 2. 获取当前用户
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");

        // 3. 生成对话UUID
        String conversationId = UUID.randomUUID().toString();

        // 4. 提取文章上下文快照
        String context = extractArticleContext(article);

        // 5. 截取文章内容（避免超出token限制）
        String articleContent = truncateContent(article.getContent());

        // 6. 调用AI生成回答
        String answer = aiUtil.generateAnswer(question, context, articleContent, null);
        if (answer == null) {
            throw new RuntimeException("AI服务暂时不可用，请稍后重试");
        }

        // 7. 创建对话记录并保存
        Conversation conversation = buildConversation(articleId, userId, conversationId,
                question, answer, context, 1);
        conversation.setLastQuestion(question);
        conversationMapper.insert(conversation);

        log.info("新对话已创建，conversationId: {}, articleId: {}, userId: {}", conversationId, articleId, userId);
        return conversation;
    }

    /**
     * 继续已有对话（追加新一轮问答）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Conversation continueConversation(String conversationId, String question) {
        // 1. 查询首轮记录，校验对话是否存在
        Conversation firstTurn = conversationMapper.findFirstTurn(conversationId);
        if (firstTurn == null) {
            throw new RuntimeException("对话不存在");
        }

        // 2. 校验对话是否已结束（is_active 为 0 表示已结束）
        if (firstTurn.getIsActive() != null && firstTurn.getIsActive() == 0) {
            throw new RuntimeException("对话已结束，无法继续提问");
        }

        // 3. 校验所有权：只有对话发起者才能继续
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        if (!userId.equals(firstTurn.getUserId())) {
            throw new RuntimeException("无权操作此对话");
        }

        // 4. 获取历史记录用于构建上下文
        List<Conversation> history = conversationMapper.findByConversationId(conversationId);
        String historyContext = buildHistoryContext(history);

        // 5. 获取文章并截取内容
        Article article = articleMapper.detail(firstTurn.getArticleId());
        String articleContext = truncateContent(
                article != null ? article.getContent() : firstTurn.getContext()
        );

        // 6. 调用AI生成回答（带入历史上下文）
        String answer = aiUtil.generateAnswer(question, firstTurn.getContext(), articleContext, historyContext);
        if (answer == null) {
            throw new RuntimeException("AI服务暂时不可用，请稍后重试");
        }

        // 7. 计算下一轮次序号
        int nextTurnCount = history.size() + 1;

        // 8. 创建新一轮对话记录并保存
        Conversation newTurn = buildConversation(firstTurn.getArticleId(), userId, conversationId,
                question, answer, firstTurn.getContext(), nextTurnCount);
        // 记录上一轮问题
        String lastQuestion = history.isEmpty() ? null : history.get(history.size() - 1).getQuestion();
        newTurn.setLastQuestion(lastQuestion);
        conversationMapper.insert(newTurn);

        log.info("对话继续，conversationId: {}, turn: {}, userId: {}", conversationId, nextTurnCount, userId);
        return newTurn;
    }

    /**
     * 获取对话完整历史记录
     */
    @Override
    public List<Conversation> getHistory(String conversationId) {
        // 1. 校验对话存在性及所有权
        Conversation firstTurn = conversationMapper.findFirstTurn(conversationId);
        if (firstTurn == null) {
            throw new RuntimeException("对话不存在");
        }

        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        if (!userId.equals(firstTurn.getUserId())) {
            throw new RuntimeException("无权查看此对话");
        }

        // 2. 返回所有轮次记录
        return conversationMapper.findByConversationId(conversationId);
    }

    /**
     * 结束对话
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endConversation(String conversationId) {
        // 1. 校验对话存在性及所有权
        Conversation firstTurn = conversationMapper.findFirstTurn(conversationId);
        if (firstTurn == null) {
            throw new RuntimeException("对话不存在");
        }

        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        if (!userId.equals(firstTurn.getUserId())) {
            throw new RuntimeException("无权操作此对话");
        }

        // 2. 将所有轮次标记为非活跃
        conversationMapper.deactivateByConversationId(conversationId);
        log.info("对话已结束，conversationId: {}", conversationId);
    }

    /**
     * 提取文章关键内容作为上下文快照
     */
    private String extractArticleContext(Article article) {
        String content = article.getContent();
        if (content != null && content.length() > 100) {
            content = content.substring(0, 100) + "...";
        }
        return "文章标题：" + article.getTitle() + "\n文章内容（摘要）：" + content;
    }

    /**
     * 截取文章内容，避免超出AI token限制
     */
    private String truncateContent(String content) {
        if (content != null && content.length() > MAX_ARTICLE_CONTENT_LENGTH) {
            return content.substring(0, MAX_ARTICLE_CONTENT_LENGTH) + "...";
        }
        return content;
    }

    /**
     * 构建对话历史上下文字符串
     */
    private String buildHistoryContext(List<Conversation> history) {
        // 只取最近 N 轮，避免上下文过长
        int startIndex = Math.max(0, history.size() - MAX_HISTORY_TURNS);
        StringBuilder sb = new StringBuilder();
        for (int i = startIndex; i < history.size(); i++) {
            Conversation turn = history.get(i);
            sb.append("Q").append(turn.getTurnCount()).append(": ").append(turn.getQuestion()).append("\n");
            if (turn.getAnswer() != null) {
                sb.append("A").append(turn.getTurnCount()).append(": ").append(turn.getAnswer()).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * 构建对话记录对象
     */
    private Conversation buildConversation(Integer articleId, Integer userId, String conversationId,
                                            String question, String answer, String context, Integer turnCount) {
        Conversation conversation = new Conversation();
        conversation.setArticleId(articleId);
        conversation.setUserId(userId);
        conversation.setConversationId(conversationId);
        conversation.setQuestion(question);
        conversation.setAnswer(answer);
        conversation.setContext(context);
        conversation.setTurnCount(turnCount);
        conversation.setIsActive(1);
        conversation.setCreateTime(LocalDateTime.now());
        conversation.setUpdateTime(LocalDateTime.now());
        return conversation;
    }
}
