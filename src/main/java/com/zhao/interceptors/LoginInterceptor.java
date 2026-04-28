package com.zhao.interceptors;

import com.zhao.pojo.Result;
import com.zhao.untils.JwtUtil;
import com.zhao.untils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

// 拦截器
@Component
public class LoginInterceptor implements HandlerInterceptor {

    // 注入JwtUtil实例（Spring自动注入单例）
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public LoginInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //令牌验证
        String token = request.getHeader("Authorization"); // 获取令牌
        // 验证token
        try {
            //在Redis中获取相同token
            ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
            String redisToken = ops.get(token);
            if (redisToken == null){
                throw new RuntimeException(); // 令牌不存在
            }

            Map<String, Object> claims = jwtUtil.parseToken(token); // 解析token  获取业务数据
            // 把业务数据存储到 ThreadLocal中
            ThreadLocalUtil.set(claims);

            return  true; // 验证成功 放行
        } catch (Exception e) {
            response.setStatus(401);
            return  false; // 验证失败 拦截
        }
    }

    // 拦截器后置方法
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        // 清除 ThreadLocal中的数据
        ThreadLocalUtil.remove();
    }
}
