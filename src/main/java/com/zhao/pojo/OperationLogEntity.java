package com.zhao.pojo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 对应数据库 operation_log 表
 */
@Data
public class OperationLogEntity {
    private Integer id;              // 日志ID
    private String username;         // 操作用户名
    private String module;           // 操作模块（如：文章管理、用户管理）
    private String operation;        // 操作类型（如：新增、删除、查询）
    private String method;           // 请求方法（如：POST /article/add）
    private String ip;               // 操作IP地址
    private Long costTime;           // 执行耗时（毫秒）
    private String status;           // 操作状态（success/fail）
    private String errorMsg;         // 错误信息（失败时记录）
    private LocalDateTime createTime; // 创建时间
}
