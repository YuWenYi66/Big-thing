package com.zhao.mapper;

import com.zhao.pojo.Category;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CategoryMapper {
    //添加分类
    @Insert("insert into category(category_name,category_alias,create_user,create_time,update_time) " +
            "values(#{categoryName},#{categoryAlias},#{createUser},#{createTime},#{updateTime}) ")
    @Options(useGeneratedKeys = true, keyProperty = "id")  // 主键回填，插入后自动设置category.id
    void addCategory(Category category);

    //查询所有文章分类
    @Select("select * from category " +
            "where create_user=#{userId}")
    List<Category> list(Integer userId);

    //获取文章分类详情
    @Select("select * from category " +
            "where id=#{id}")
    Category detail(Integer id);

    //更新分类
    @Update("update category " +
            "set category_name=#{categoryName},category_alias=#{categoryAlias},update_time=#{updateTime} " +
            "where id=#{id}" )
    void update(Category category);

    //删除分类
    @Update("delete from category " +
            "where id=#{id}")
    void delete(Integer id);
}
