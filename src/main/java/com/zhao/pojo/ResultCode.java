package com.zhao.pojo;

/**
 * 统一响应码枚举 - 集中管理所有业务状态码
 */
public enum ResultCode {
    
    // 成功响应
    SUCCESS(0, "操作成功"),
    
    // 通用错误
    ERROR(1, "操作失败"),
    
    // 参数相关错误
    PARAM_ERROR(2, "参数错误"),
    PARAM_MISSING(3, "缺少必要参数"),
    PARAM_INVALID(4, "参数格式无效"),
    
    // 认证授权相关
    UNAUTHORIZED(1000, "未授权，请先登录"),
    TOKEN_EXPIRED(1001, "Token已过期"),
    TOKEN_INVALID(1002, "Token无效"),
    
    // 资源相关
    NOT_FOUND(2000, "资源不存在"),
    DUPLICATE(2001, "资源已存在"),
    
    // 业务相关错误
    BUSINESS_ERROR(3000, "业务处理失败"),
    FILE_TOO_LARGE(3001, "文件大小超过限制"),
    FILE_TYPE_NOT_SUPPORTED(3002, "文件格式不支持"),
    
    // 系统错误
    SYSTEM_ERROR(5000, "系统异常，请联系管理员"),
    DATABASE_ERROR(5001, "数据库操作失败");
    
    private final Integer code;
    private final String message;
    
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public Integer getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
}
