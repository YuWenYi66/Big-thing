package com.zhao.service.impl;

import com.zhao.pojo.User;

/**
 * 用户服务接口
 * 定义用户相关的业务操作方法
 */
public interface UserService {
    /**
     * 根据用户名查询用户信息
     * @param username 用户名
     * @return 用户对象，不存在则返回null
     */
    User findUserName(String username);

    /**
     * 用户登录业务
     * 包含用户验证、密码校验、Token生成和Redis存储
     * @param username 用户名
     * @param password 密码（明文）
     * @return JWT Token字符串
     * @throws RuntimeException 用户名不存在或密码错误时抛出
     */
    String login(String username, String password);

    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码（明文，会在Service层加密）
     */
    void register(String username, String password);

    /**
     * 更新用户基本信息
     * @param user 包含更新信息的用户对象
     */
    void update(User user);

    /**
     * 更新用户头像
     * @param avatarUrl 头像URL地址
     */
    void updateAvatar(String avatarUrl);

    /**
     * 修改用户密码
     * 包含原密码校验、新密码一致性验证和密码更新
     * @param oldPwd 原密码（明文）
     * @param newPwd 新密码（明文）
     * @param rePwd 确认密码（明文）
     * @throws RuntimeException 参数缺失、原密码错误或两次密码不一致时抛出
     */
    void updatePwd(String oldPwd, String newPwd, String rePwd);
}
