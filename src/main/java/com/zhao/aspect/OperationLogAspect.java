package com.zhao.aspect;

import com.zhao.anno.OperationLog;
import com.zhao.service.impl.AsyncLogService;
import com.zhao.pojo.OperationLogEntity;
import com.zhao.untils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 操作日志AOP切面
 * 自动拦截所有带@OperationLog注解的方法，记录操作日志
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {
    
    @Autowired
    private AsyncLogService asyncLogService;
    
    /**
     * 环绕通知：拦截所有带@OperationLog注解的方法
     * 
     * 执行流程：
     * 1. 方法执行前：记录开始时间
     * 2. 执行目标方法
     * 3. 方法执行后：记录结束时间，计算耗时
     * 4. 组装日志对象，插入数据库
     */
    @Around("@annotation(com.zhao.anno.OperationLog)")
    public Object recordOperationLog(ProceedingJoinPoint joinPoint) throws Throwable {
        // 步骤1：记录开始时间
        long startTime = System.currentTimeMillis();
        
        // 步骤2：获取请求相关信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        
        // 步骤3：获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog annotation = method.getAnnotation(OperationLog.class);
        
        // 步骤4：执行目标方法
        Object result = null;
        String status = "success";
        String errorMsg = null;
        
        try {
            result = joinPoint.proceed();  // 执行目标方法
            return result;
        } catch (Throwable e) {
            status = "fail";
            errorMsg = e.getMessage();
            throw e;  // 异常继续抛出，不影响业务
        } finally {
            // 步骤5：计算耗时
            long costTime = System.currentTimeMillis() - startTime;
            
            // 步骤6：组装日志对象
            OperationLogEntity logEntity = new OperationLogEntity();
            
            // 从ThreadLocal获取当前登录用户名
            try {
                Map<String, Object> userMap = ThreadLocalUtil.get();
                if (userMap != null) {
                    logEntity.setUsername((String) userMap.get("username"));
                }
            } catch (Exception e) {
                log.warn("获取用户信息失败", e);
            }
            
            // 设置其他字段
            logEntity.setModule(annotation.module());
            logEntity.setOperation(annotation.operation());
            logEntity.setMethod(request.getMethod() + " " + request.getRequestURI());
            logEntity.setIp(getClientIp(request));
            logEntity.setCostTime(costTime);
            logEntity.setStatus(status);
            logEntity.setErrorMsg(errorMsg);
            logEntity.setCreateTime(LocalDateTime.now());
            
            // 步骤7：异步插入数据库（不阻塞主业务流程）
            try {
                asyncLogService.saveLog(logEntity);
            } catch (Exception e) {
                log.error("操作日志记录失败", e);
            }
        }
    }
    
    /**
     * 获取客户端真实IP地址
     * 考虑反向代理情况（如Nginx）
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果是多级代理，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
