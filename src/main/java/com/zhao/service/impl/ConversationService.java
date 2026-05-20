package com.zhao.service.impl;

import com.zhao.pojo.Conversation;

import java.util.List;

/**
 * AI对话 Service 接口
 */
public interface ConversationService {

    /**
     * 开始新对话（立即生成AI回答）
     * @param articleId 文章ID
     * @param question  用户问题
     * @return 首轮对话记录（含问题与AI回答）
     */
    Conversation startConversation(Integer articleId, String question);

    /**
     * 继续已有对话（追加新一轮问答）
     * @param conversationId 对话UUID
     * @param question       用户新问题
     * @return 新一轮对话记录
     */
    Conversation continueConversation(String conversationId, String question);

    /**
     * 获取对话完整历史记录（按轮次升序）
     * @param conversationId 对话UUID
     * @return 所有轮次的对话记录列表
     */
    List<Conversation> getHistory(String conversationId);

    /**
     * 结束对话（将该对话所有轮次标记为非活跃）
     * @param conversationId 对话UUID
     */
    void endConversation(String conversationId);
}
