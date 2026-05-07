package com.zhao.controller;

import com.zhao.anno.OperationLog;
import com.zhao.anno.RateLimit;
import com.zhao.pojo.Result;
import com.zhao.pojo.ResultCode;
import com.zhao.pojo.User;
import com.zhao.service.impl.UserService;
import com.zhao.untils.ThreadLocalUtil;
import org.hibernate.validator.constraints.URL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Pattern;
import java.util.Map;

/**
 * 用户控制器
 * 处理用户相关的HTTP请求，包括注册、登录、信息查询和更新等
 */
@RestController
@RequestMapping("/user")
@Validated
public class UserController {

    @Autowired
    private UserService userService;  // 用户服务层，处理业务逻辑
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;  // Redis操作模板，用于Token管理

    /**
     * 用户注册接口
     * 
     * 限流保护: 60秒内最多3次请求,防止恶意批量注册
     * @param username 用户名(2-15位非空白字符)
     * @param password 密码(6-15位非空白字符)
     * @return 注册结果
     */
    @PostMapping("/register")
    @RateLimit(timeWindow = 60, maxRequests = 3)  // 60秒内最多3次
    public Result register(@Pattern(regexp = "^\\S{2,15}$")String username, @Pattern(regexp = "^\\S{6,15}$")String password){
        //查询用户
        User u = userService.findUserName(username);
        if (u == null){
            //未占用，注册
            userService.register(username, password);
            return Result.success();
        }else{
            return Result.error(ResultCode.DUPLICATE, "用户名已占用");
        }
    }

    /**
     * 用户登录接口
     * 
     * 限流保护: 60秒内最多5次请求,防止暴力破解密码
     * @param username 用户名(2-15位非空白字符)
     * @param password 密码(6-15位非空白字符)
     * @return 包含JWT Token的响应结果
     */
    @PostMapping("/login")
    @RateLimit(timeWindow = 60, maxRequests = 5)  // 60秒内最多5次
    public Result<String> login(@Pattern(regexp = "^\\S{2,15}$")String username, @Pattern(regexp = "^\\S{6,15}$")String password){
        String token = userService.login(username, password);
        return Result.success(token);
    }

    // 获取用户详细信息
    @GetMapping("/userInfo")
    public Result<User> getUserInfo(/*@RequestHeader(name = "Authorization") String  token*/){
        //根据token中的用户名查询用户信息
        /*Map<String, Object> map = JwtUtil.parseToken(token); // 解析token
        String username = (String) map.get("username"); // 获取用户名*/
        Map<String, Object> map = ThreadLocalUtil.get(); // 获取业务数据
        String username = (String) map.get("username"); // 获取用户名


        User u = userService.findUserName(username); // 根据用户名查询用户信息

        return Result.success(u);
    }

    // 更新用户信息

    @PutMapping("/update")
    @OperationLog(module = "用户管理", operation = "更新用户信息")
    public Result update(@RequestBody @Validated User user){
        userService.update(user);
        return Result.success();
    }

    // 更新用户头像
    @PatchMapping("/updateAvatar")
    public Result updateAvatar(@RequestParam  @URL String avatarUrl){
        userService.updateAvatar(avatarUrl);
        return Result.success();
    }

    /**
     * 修改用户密码接口
     * 
     * 限流保护: 60秒内最多5次请求,防止暴力破解密码
     * @param params 请求参数，包含old_pwd、new_pwd、re_pwd
     * @param token 从请求头获取的Authorization Token
     * @return 操作结果
     */
    @PatchMapping("/updatePwd")
    @RateLimit(timeWindow = 60, maxRequests = 5)  // 60秒内最多5次
    @OperationLog(module = "用户管理", operation = "修改密码")
    public Result updatePwd(@RequestBody Map<String, String> params, @RequestHeader("Authorization") String token){
        // 调用Service层处理修改密码业务逻辑（参数校验、密码验证、更新数据库）
        userService.updatePwd(params.get("old_pwd"), params.get("new_pwd"), params.get("re_pwd"));
        
        // 删除Redis中的当前Token，使其失效（强制重新登录）
        stringRedisTemplate.delete(token);
        
        return Result.success();
    }
}
