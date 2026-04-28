package com.zhao.mapper;

import com.zhao.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    //查询用户（根据用户名）
    @Select("select * " +
            "from user " +
            "where username=#{username}")
    User findUserName(String username);


    //添加用户
    @Select("insert into user(username,password,create_time,update_time) " +
            " values(#{username},#{password},now(),now())")
    void addUser(String username, String password);

    //更新用户信息
    @Update("update user " +
            " set username=#{username},nickname=#{nickname},email=#{email},update_time=#{updateTime}" +
            " where id=#{id}")
    void update(User user);

    //更新用户头像
    @Update("update user " +
            "set user_pic=#{avatarUrl},update_time=now() " +
            "where id=#{id}")
    void updateAvatar(String avatarUrl,Integer id);

    //修改密码

    @Update("update user " +
            "set password=#{md5String},update_time=now() " +
            "where id=#{id}")
    void updatePwd(String md5String, Integer id);
}
