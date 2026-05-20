package com.zhao.controller;

import com.zhao.anno.OperationLog;
import com.zhao.pojo.Conversation;
import com.zhao.pojo.Result;
import com.zhao.service.impl.ConversationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * AI对话 Controller
 */
@RestController
@RequestMapping("/conversation")
@Validated
public class ConversationController {

    @Autowired
    private ConversationService conversationService;

    /**
     * 开始新对话（立即生成AI回答）
     * @param articleId 文章ID
     * @param question  用户问题
     * @return 首轮对话记录
     */
    @PostMapping("/start")
    @OperationLog(module = "AI对话管理", operation = "开始新对话")
    public Result<Conversation> start(
            @NotNull(message = "文章ID不能为空") @RequestParam Integer articleId,
            @NotBlank(message = "问题不能为空") @RequestParam String question) {
        Conversation conversation = conversationService.startConversation(articleId, question);
        return Result.success(conversation);
    }

    /**
     * 继续已有对话
     * @param conversationId 对话UUID
     * @param question       用户新问题
     * @return 新一轮对话记录
     */
    @PostMapping("/ask")
    @OperationLog(module = "AI对话管理", operation = "继续对话")
    public Result<Conversation> ask(
            @NotBlank(message = "对话ID不能为空") @RequestParam String conversationId,
            @NotBlank(message = "问题不能为空") @RequestParam String question) {
        Conversation conversation = conversationService.continueConversation(conversationId, question);
        return Result.success(conversation);
    }

    /**
     * 获取对话历史记录
     * @param conversationId 对话UUID
     * @return 所有轮次的对话记录列表（按轮次升序）
     */
    @GetMapping("/history/{conversationId}")
    public Result<List<Conversation>> history(@PathVariable String conversationId) {
        List<Conversation> history = conversationService.getHistory(conversationId);
        return Result.success(history);
    }

    /**
     * 结束对话
     * @param conversationId 对话UUID
     * @return 操作结果
     */
    @PostMapping("/end/{conversationId}")
    @OperationLog(module = "AI对话管理", operation = "结束对话")
    public Result end(@PathVariable String conversationId) {
        conversationService.endConversation(conversationId);
        return Result.success();
    }
}
