package com.zhao.pojo;



import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;
// lombok 在编译阶段为实体类自动生成setter getter toString 方法
// pom文件引入依赖 实体类上添加注解
@Data
public class User {
    @NotNull
    private Integer id;//主键ID
    private String username;//用户名
    @JsonIgnore // 忽略字段(让springmvc把当前对象转换成json字符串的时候，忽略password，最终json字符串没有password这个属性)
    private String password;//密码

    @NotEmpty
    @Pattern(regexp = "^\\S{1,9}$")
    private String nickname;//昵称

    @NotEmpty
    @Email
    private String email;//邮箱
    private String userPic;//用户头像地址
    private LocalDateTime createTime;//创建时间
    private LocalDateTime updateTime;//更新时间
}
