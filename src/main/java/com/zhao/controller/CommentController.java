package com.zhao.controller;

import com.zhao.anno.RateLimit;
import com.zhao.pojo.Comment;
import com.zhao.pojo.Result;
import com.zhao.service.impl.CommentService;
import com.zhao.untils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 评论控制器
 * 处理评论相关的HTTP请求
 */
@RestController
@RequestMapping("/comment")
@Validated
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    /**
     * 发表评论接口
     * 
     * 限流保护: 60秒内最多10次请求，防止恶意刷评论
     * 
     * @param comment 评论对象（需包含articleId、content，parentId可选）
     * @return 操作结果
     */
    @PostMapping("/add")
    @RateLimit(timeWindow = 60, maxRequests = 10)
    public Result addComment(@RequestBody @Validated Comment comment) {
        commentService.addComment(comment);
        return Result.success();
    }
    
    /**
     * 查询文章评论列表接口
     * 
     * 返回树形结构：顶级评论 + 子评论列表
     * 
     * @param articleId 文章ID
     * @return 评论树形列表
     */
    @GetMapping("/list")
    public Result listComments(@NotNull(message = "文章ID不能为空") @RequestParam Integer articleId) {
        List<Comment> comments = commentService.listByArticleId(articleId);
        return Result.success(comments);
    }
    
    /**
     * 点赞/取消点赞接口
     * 
     * 自动判断：已点赞则取消，未点赞则点赞
     * 
     * @param commentId 评论ID
     * @return 操作结果
     */
    @PostMapping("/like/{commentId}")
    @RateLimit(timeWindow = 60, maxRequests = 20)
    public Result likeComment(@PathVariable Integer commentId) {
        // 从ThreadLocal获取当前登录用户ID
        Map<String, Object> userMap = ThreadLocalUtil.get();
        Integer userId = (Integer) userMap.get("id");
        
        commentService.likeComment(commentId, userId);
        return Result.success();
    }
    
    /**
     * 删除评论接口
     * 
     * 权限校验：只能删除自己的评论
     * 级联删除：删除顶级评论时会同时删除所有子评论
     * 
     * @param commentId 评论ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{commentId}")
    public Result deleteComment(@PathVariable Integer commentId) {
        // 从ThreadLocal获取当前登录用户ID
        Map<String, Object> userMap = ThreadLocalUtil.get();
        Integer userId = (Integer) userMap.get("id");
        
        commentService.deleteComment(commentId, userId);
        return Result.success();
    }
}
