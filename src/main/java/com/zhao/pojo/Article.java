package com.zhao.pojo;


import com.zhao.anno.State;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;

@Data
public class Article {
    private Integer id;//主键ID
    @NotEmpty
    @Pattern(regexp = "^\\S{1,10}$")
    private String title;//文章标题
    @NotEmpty
    private String content;//文章内容
    @NotEmpty
    @URL
    private String coverImg;//封面图像
    @State
    private String state;//发布状态 已发布|草稿
    @NotNull
    private Integer categoryId;//文章分类id
    private Integer createUser;//创建人ID
    private LocalDateTime createTime;//创建时间
    private LocalDateTime updateTime;//更新时间
    
    // AI 自动打标相关字段
    private String aiCategory; // AI分析的分类
    private String aiTags;     // AI分析的标签(JSON格式)
    
    // AI自动摘要相关字段
    private String summary; // AI生成的文章摘要

    // AI内容质量检测相关字段
    private Integer qualityScore; // 质量评分(0-100)
    private Boolean isSafe;       // 是否安全(true=无敏感内容)
    private String qualityReason; // 评估原因说明
    
    // 关联查询字段（非数据库字段）
    private String categoryName;   // 分类名称
    private String createUserName; // 创建者用户名
}
