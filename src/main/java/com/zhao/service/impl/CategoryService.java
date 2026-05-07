package com.zhao.service.impl;

import com.zhao.pojo.Category;

import java.util.List;

public interface CategoryService {

    //添加分类
    void addCategory(Category category);

    //查询所有文章分类
    List<Category> list();

    //查询分类详情
    Category detail(Integer id);

    //更新分类
    void update(Category category);

    //删除分类
    void delete(Integer id);
}
