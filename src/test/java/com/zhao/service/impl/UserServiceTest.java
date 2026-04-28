package com.zhao.service.impl;

import com.zhao.mapper.UserMapper;
import com.zhao.pojo.User;
import com.zhao.untils.JwtUtil;
import com.zhao.untils.Md5Util;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务单元测试
 * 测试核心业务逻辑: 注册、登录、查询
 */
@SpringBootTest
@Transactional  // 测试结束后自动回滚，不污染数据库
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    private String testUsername;
    private String testPassword;

    @BeforeEach
    void setUp() {
        // 使用UUID生成唯一用户名,避免重复冲突 (格式: test_a1b2c3d4)
        testUsername = "test_" + UUID.randomUUID().toString().substring(0, 8);
        testPassword = "123456";
        
        // 清理可能的残留缓存
        stringRedisTemplate.delete("user:info:" + testUsername);
    }
    
    @AfterEach
    void tearDown() {
        // 测试结束后清理缓存,避免影响其他测试
        stringRedisTemplate.delete("user:info:" + testUsername);
    }

    /**
     * 测试1: 用户注册成功
     */
    @Test
    void testRegister() {
        // 执行注册
        assertDoesNotThrow(() -> userService.register(testUsername, testPassword));
        
        // 验证数据库中已存在该用户
        User user = userMapper.findUserName(testUsername);
        assertNotNull(user, "注册用户应该存在于数据库中");
        assertEquals(testUsername, user.getUsername());
        assertEquals(Md5Util.getMD5String(testPassword), user.getPassword(), "密码应该被MD5加密");
    }

    /**
     * 测试2: 重复注册(用户名已存在)
     */
    @Test
    void testRegisterDuplicateUsername() {
        // 先注册一次
        userService.register(testUsername, testPassword);
        
        // 清除缓存,确保第二次注册时能查到数据库中的用户
        stringRedisTemplate.delete("user:info:" + testUsername);
        
        // 再次注册相同用户名,应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            userService.register(testUsername, testPassword);
        }, "重复注册应该抛出异常");
    }

    /**
     * 测试3: 用户登录成功
     */
    @Test
    void testLoginSuccess() {
        // 先注册用户
        userService.register(testUsername, testPassword);
        
        // 执行登录
        String token = userService.login(testUsername, testPassword);
        
        // 验证Token不为空
        assertNotNull(token, "登录成功应该返回Token");
        assertFalse(token.isEmpty(), "Token不应该为空");
        
        // 验证Token可以解析
        Map<String, Object> claims = jwtUtil.parseToken(token);
        assertEquals(testUsername, claims.get("username"));
        
        // 验证Token已存入Redis
        String redisToken = stringRedisTemplate.opsForValue().get(token);
        assertEquals(token, redisToken, "Token应该存储在Redis中");
    }

    /**
     * 测试4: 登录失败-用户名不存在
     */
    @Test
    void testLoginUserNotFound() {
        assertThrows(RuntimeException.class, () -> {
            userService.login("nonexistent_user_" + UUID.randomUUID().toString().substring(0, 6), "123456");
        }, "用户名不存在应该抛出异常");
    }

    /**
     * 测试5: 登录失败-密码错误
     */
    @Test
    void testLoginWrongPassword() {
        // 先注册用户
        userService.register(testUsername, testPassword);
        
        // 用错误密码登录
        assertThrows(RuntimeException.class, () -> {
            userService.login(testUsername, "wrong_password");
        }, "密码错误应该抛出异常");
    }

    /**
     * 测试6: 查询用户信息
     */
    @Test
    void testFindUserName() {
        // 先注册用户
        userService.register(testUsername, testPassword);
        
        // 查询用户
        User user = userService.findUserName(testUsername);
        
        // 验证查询结果
        assertNotNull(user, "应该能查询到刚注册的用户");
        assertEquals(testUsername, user.getUsername());
        
        // 验证缓存已写入
        String cachedJson = stringRedisTemplate.opsForValue().get("user:info:" + testUsername);
        assertNotNull(cachedJson, "用户信息应该被缓存");
    }

    /**
     * 测试7: 查询不存在的用户
     */
    @Test
    void testFindNonExistentUser() {
        User user = userService.findUserName("nonexistent_user_" + UUID.randomUUID().toString().substring(0, 6));
        assertNull(user, "查询不存在的用户应该返回null");
    }

    /**
     * 测试8: 缓存命中测试
     */
    @Test
    void testCacheHit() {
        // 先注册用户
        userService.register(testUsername, testPassword);
        
        // 第一次查询(缓存未命中,查DB)
        User user1 = userService.findUserName(testUsername);
        assertNotNull(user1);
        
        // 第二次查询(应该命中缓存)
        User user2 = userService.findUserName(testUsername);
        assertNotNull(user2);
        
        // 验证两次查询结果一致
        assertEquals(user1.getId(), user2.getId());
        assertEquals(user1.getUsername(), user2.getUsername());
    }
}
