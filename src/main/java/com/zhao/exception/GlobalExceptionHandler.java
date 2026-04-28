package com.zhao.exception;

import com.zhao.pojo.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一捕获并处理Controller层抛出的各类异常，返回标准化的Result响应
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    // 创建日志记录器，用于记录异常信息
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * 处理参数校验异常 (@Validated/@Valid)
     * 当请求参数不符合校验规则时触发（如：@NotEmpty、@Email等）
     * 例如：用户注册时用户名为空，会返回"用户名不能为空"
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleValidationException(MethodArgumentNotValidException e) {
        // 提取所有字段错误信息，用逗号拼接
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)  // 获取每个字段的错误提示
                .collect(Collectors.joining(", "));   // 多个错误用逗号分隔
        return Result.error(StringUtils.hasLength(message) ? message : "参数校验失败");
    }
    
    /**
     * 处理绑定异常
     * 当请求参数类型不匹配或格式错误时触发（如：字符串转整数失败）
     */
    @ExceptionHandler(BindException.class)
    public Result handleBindException(BindException e) {
        // 提取所有字段错误信息，用逗号拼接
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return Result.error(StringUtils.hasLength(message) ? message : "参数绑定失败");
    }
    
    /**
     * 处理业务异常 (RuntimeException)
     * 当Service层抛出RuntimeException时触发（如：权限不足、数据不存在）
     * 例如：删除他人文章时抛出"无权删除此文章"
     */
    @ExceptionHandler(RuntimeException.class)
    public Result handleRuntimeException(RuntimeException e) {
        // 直接返回异常中的自定义消息
        return Result.error(StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "业务操作失败");
    }
    
    /**
     * 处理其他未预期的系统异常
     * 作为兜底处理器，捕获所有未被上述处理器处理的异常
     * 生产环境应记录日志而非打印堆栈
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        // 使用SLF4J日志框架记录错误信息（包含完整堆栈）
        log.error("系统发生未预期异常: ", e);
        // 不暴露具体错误信息，防止敏感信息泄露
        return Result.error("系统异常，请联系管理员");
    }
}

