package com.zhao.controller;

import com.zhao.anno.OperationLog;
import com.zhao.pojo.Category;
import com.zhao.pojo.Result;
import com.zhao.pojo.ResultCode;
import com.zhao.service.impl.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {
    @Autowired
    private CategoryService categoryService;

    //添加文章分类
    @PostMapping
    @OperationLog(module = "分类管理", operation = "新增分类")
    public Result addCategory(@RequestBody @Validated(Category.Add.class) Category category) {
        categoryService.addCategory(category);
        return Result.success();
    }

    //文章分类列表查询
    @GetMapping
    public Result<List<Category>> list() {
        List<Category> cs = categoryService.list();
        return Result.success(cs);
    }

    // 获取文章分类详情
    @GetMapping("/detail")
    public Result<Category> detail(Integer id){
        Category category = categoryService.detail(id);
        if (category == null) {
            return Result.error(ResultCode.NOT_FOUND, "文章分类不存在");
        }
        return Result.success(category);
    }

    // 更新文章分类
    @PutMapping
    @OperationLog(module = "分类管理", operation = "更新分类")
    public Result update(@RequestBody @Validated(Category.Update.class) Category category){
        categoryService.update(category);
        return Result.success();
    }

    // 删除文章分类
    @DeleteMapping
    @OperationLog(module = "分类管理", operation = "删除分类")
    public Result delete(Integer id){
        // 判断分类是否存在
        Category category = categoryService.detail(id);
        if (category == null) {
        return Result.error(ResultCode.NOT_FOUND, "文章分类不存在");
        }
        categoryService.delete(id);
        return Result.success();
    }

}