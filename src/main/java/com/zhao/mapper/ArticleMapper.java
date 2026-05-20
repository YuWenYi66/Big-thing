package com.zhao.mapper;

import com.zhao.pojo.Article;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ArticleMapper {
    //添加文章
    @Insert("insert into article(title,content,cover_img,state,category_id,create_user,create_time,update_time) " +
            "values(#{title},#{content},#{coverImg},#{state},#{categoryId},#{createUser},#{createTime},#{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")  // 主键回填，插入后自动设置article.id
    void addArticle(Article article);

    //文章分类列表查询
    List<Article> list(Integer userId, Integer categoryId, String state);

    //文章详情查询
    Article detail(Integer id);

    //更新文章
    void update(Article article);

    //删除文章
    void delete(Integer id);

    // 根据ID更新AI分析结果（使用XML动态SQL）
    void updateAiTags(@Param("id") Integer id, @Param("aiCategory") String aiCategory, @Param("aiTags") String aiTags);
    
    /**
     * 根据ID更新AI内容质量检测结果
     * @param id 文章ID
     * @param qualityScore 质量评分(0-100)
     * @param isSafe 是否安全
     * @param qualityReason 评估原因
     */
    void updateQualityCheck(@Param("id") Integer id,
                           @Param("qualityScore") Integer qualityScore,
                           @Param("isSafe") Boolean isSafe,
                           @Param("qualityReason") String qualityReason);

    /**
     * 根据ID更新AI生成的文章摘要
     * @param id 文章ID
     * @param summary AI生成的文章摘要
     */
    void updateSummary(@Param("id") Integer id, @Param("summary") String summary);
    
    /**
     * 统计指定分类下的文章数量
     * 用于删除分类前检查是否有文章引用
     * @param categoryId 分类ID
     * @return 文章数量，0表示该分类下无文章
     */
    @Select("select count(*) from article where category_id = #{categoryId}")
    Integer countByCategoryId(Integer categoryId);
}
