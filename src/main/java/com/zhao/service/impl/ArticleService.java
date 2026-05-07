package com.zhao.service.impl;

import com.zhao.pojo.Article;
import com.zhao.pojo.PageBean;

public interface ArticleService {
    //添加文章
    void addArticle(Article article);

    //文章分类列表查询
    PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state);

    //文章详情查询
    Article detail(Integer id);

    //文章更新
    void update(Article article);

    //文章删除
    void delete(Integer id);
}
