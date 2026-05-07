package com.zhao.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhao.mapper.UserMapper;
import com.zhao.pojo.User;
import com.zhao.untils.JwtUtil;
import com.zhao.untils.Md5Util;
import com.zhao.untils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 * 实现用户相关的业务逻辑，包括登录、注册、信息更新等
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService{
    
    @Autowired
    private UserMapper userMapper;  // 用户数据访问层
    
    @Autowired
    private JwtUtil jwtUtil;  // JWT工具类，用于生成和解析Token
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;  // Redis操作模板
    
    @Autowired
    private ObjectMapper objectMapper;  // JSON序列化工具
    
    /**
     * 根据用户名查询用户信息(带Redis缓存)
     * 采用Cache-Aside模式:
     * 1. 先查Redis,命中直接返回
     * 2. 未命中查DB,写入Redis并设置30分钟过期
     * 
     * @param username 用户名
     * @return 用户对象
     */
    @Override
    public User findUserName(String username) {
        // 构建缓存Key: user:info:{username}
        String cacheKey = "user:info:" + username;
        
        try {
            // 步骤1: 尝试从Redis获取缓存
            ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
            String cachedUserJson = ops.get(cacheKey);
            
            if (cachedUserJson != null && !cachedUserJson.isEmpty()) {
                // 缓存命中,反序列化JSON为User对象
                log.debug("用户信息缓存命中: {}", username);
                return objectMapper.readValue(cachedUserJson, User.class);
            }
        } catch (JsonProcessingException e) {
            log.error("用户信息缓存反序列化失败: {}", username, e);
            // 反序列化失败,继续查DB
        }
        
        // 步骤2: 缓存未命中,查询数据库
        User user = userMapper.findUserName(username);
        
        if (user != null) {
            try {
                // 步骤3: 将User对象序列化为JSON,写入Redis,设置30分钟过期
                String userJson = objectMapper.writeValueAsString(user);
                stringRedisTemplate.opsForValue().set(cacheKey, userJson, 30, TimeUnit.MINUTES);
                log.debug("用户信息已缓存: {}", username);
            } catch (JsonProcessingException e) {
                log.error("用户信息缓存序列化失败: {}", username, e);
                // 序列化失败不影响主流程,仅记录日志
            }
        }
        
        return user;
    }

    /**
     * 用户登录业务逻辑
     * 流程：
     * 1. 根据用户名查询用户，判断用户是否存在
     * 2. 校验密码是否正确（MD5加密后比对）
     * 3. 生成JWT Token，包含用户ID和用户名
     * 4. 将Token存入Redis，设置12小时过期时间
     * 
     * @param username 用户名
     * @param password 明文密码
     * @return JWT Token字符串
     * @throws RuntimeException 用户名不存在或密码错误时抛出异常
     */
    @Override
    public String login(String username, String password) {
        // 步骤1：查询用户是否存在
        User user = userMapper.findUserName(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        
        // 步骤2：校验密码（将输入的密码MD5加密后与数据库中的密文比对）
        if (!Md5Util.getMD5String(password).equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 步骤3：生成JWT Token，将用户ID和用户名放入Claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("username", user.getUsername());
        String token = jwtUtil.genToken(claims);
        
        // 步骤4：将Token存入Redis，设置12小时过期，用于Token有效性验证
        ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
        ops.set(token, token, 12, TimeUnit.HOURS);
        
        return token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务，任何异常都回滚
    public void register(String username, String password) {
        // 步骤1: 检查用户名是否已存在
        User existUser = userMapper.findUserName(username);
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 步骤2: 密码加密
        String md5Pwd = Md5Util.getMD5String(password);
        
        // 步骤3: 添加用户
        userMapper.addUser(username, md5Pwd);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务，保证数据一致性
    public void update(User user) {
        // 步骤1: 从ThreadLocal获取当前用户的旧用户名(用于清除缓存)
        Map<String, Object> map = ThreadLocalUtil.get();
        String oldUsername = (String) map.get("username");
        
        // 步骤2: 更新数据库
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
        
        // 步骤3: 清除旧用户名的缓存(保证缓存一致性)
        clearUserCache(oldUsername);
        
        // 步骤4: 如果用户名被修改,还需要清除新用户名的缓存并强制重新登录
        if (!oldUsername.equals(user.getUsername())) {
            clearUserCache(user.getUsername());
            
            // 步骤5: 用户名修改后,删除当前Token,强制重新登录(因为JWT中的username无法修改)
            try {
                org.springframework.web.context.request.ServletRequestAttributes attributes = 
                    (org.springframework.web.context.request.ServletRequestAttributes) 
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    String token = attributes.getRequest().getHeader("Authorization");
                    if (token != null) {
                        stringRedisTemplate.delete(token);
                        log.info("用户名已修改,删除Token强制重新登录: {} -> {}", oldUsername, user.getUsername());
                    }
                }
            } catch (Exception e) {
                log.warn("删除Token失败", e);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务
    public void updateAvatar(String avatarUrl) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer id = (Integer)map.get("id");
        String username = (String)map.get("username");
        
        userMapper.updateAvatar(avatarUrl, id);
        
        // 清除用户信息缓存
        clearUserCache(username);
    }

    /**
     * 修改用户密码业务逻辑
     * 流程：
     * 1. 校验参数完整性（原密码、新密码、确认密码）
     * 2. 从ThreadLocal获取当前登录用户信息
     * 3. 校验原密码是否正确
     * 4. 校验新密码和确认密码是否一致
     * 5. 更新密码到数据库（MD5加密后存储）
     * 
     * @param oldPwd 原密码（明文）
     * @param newPwd 新密码（明文）
     * @param rePwd 确认密码（明文）
     * @throws RuntimeException 参数缺失、原密码错误或两次密码不一致时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务，任何异常都回滚
    public void updatePwd(String oldPwd, String newPwd, String rePwd) {
        // 步骤1：校验参数完整性
        if (!StringUtils.hasLength(oldPwd) || !StringUtils.hasLength(newPwd) || !StringUtils.hasLength(rePwd)) {
            throw new RuntimeException("缺少参数");
        }
        
        // 步骤2：从ThreadLocal获取当前登录用户的ID和用户名
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer id = (Integer) map.get("id");
        String username = (String) map.get("username");
        
        // 步骤3：查询用户信息，校验原密码是否正确
        User loginUser = userMapper.findUserName(username);
        if (!Md5Util.getMD5String(oldPwd).equals(loginUser.getPassword())) {
            throw new RuntimeException("原密码输入错误");
        }
        
        // 步骤4：校验新密码和确认密码是否一致
        if (!newPwd.equals(rePwd)) {
            throw new RuntimeException("新密码和确认密码不一致");
        }
        
        // 步骤5：将新密码MD5加密后更新到数据库
        userMapper.updatePwd(Md5Util.getMD5String(newPwd), id);
        
        // 清除用户信息缓存(密码修改后强制重新登录)
        clearUserCache(username);
    }
    
    /**
     * 清除指定用户的缓存信息
     * 在用户信息更新(基本信息、头像、密码)后调用,保证缓存一致性
     * 
     * @param username 用户名
     */
    private void clearUserCache(String username) {
        String cacheKey = "user:info:" + username;
        stringRedisTemplate.delete(cacheKey);
    }
}
