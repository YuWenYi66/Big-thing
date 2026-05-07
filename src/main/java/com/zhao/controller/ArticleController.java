package com.zhao.controller;


import com.zhao.anno.OperationLog;
import com.zhao.mapper.ArticleMapper;
import com.zhao.pojo.Article;
import com.zhao.pojo.PageBean;
import com.zhao.pojo.Result;
import com.zhao.service.impl.ArticleService;
import com.zhao.untils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.websocket.server.PathParam;
import java.util.Map;

@RestController
@RequestMapping("/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    //新增文章
    @PostMapping
    @OperationLog(module = "文章管理", operation = "新增文章")
    public Result addArticle(@RequestBody @Validated Article article){
        articleService.addArticle(article);
        return Result.success();
    }

    // 文章分类列表查询
    @GetMapping
    public Result<PageBean<Article>> list(Integer pageNum,// 当前页码
                                          Integer pageSize, // 每页显示的条数
                                          @RequestParam (required = false) Integer categoryId, // 分类ID
                                          @RequestParam (required = false) String state // 发布状态
    ){
        PageBean<Article> pageBean = articleService.list(pageNum,pageSize,categoryId,state);
        return Result.success(pageBean);
    }

    //获取文章详情
    @GetMapping("/{id}")
    public Result<Article> detail(@PathVariable Integer id){
        Article article = articleService.detail(id);
        return Result.success(article);
    }

    //更新文章
    @PutMapping
    @OperationLog(module = "文章管理", operation = "更新文章")
    public Result update(@RequestBody @Validated Article article){
        articleService.update(article);
        return Result.success();
    }

    //删除文章
    @DeleteMapping
    @OperationLog(module = "文章管理", operation = "删除文章")
    public Result delete(@RequestParam Integer id){
        articleService.delete(id);
        return Result.success();
    }




}
