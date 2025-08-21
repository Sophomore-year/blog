package com.example.controller;

import com.example.common.Result;
import com.example.entity.Blog;
import com.example.service.BlogService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blog")
public class BlogController {
    @Resource
    private BlogService blogService;

    @PostMapping("/add")
    public Result add(@RequestBody Blog blog) {
        blogService.add(blog);
        return Result.success();
    }


    @DeleteMapping("/deleteById/{id}")
    public Result deleteById(@PathVariable Integer id) {
        blogService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        blogService.deleteBatch(ids);
        return Result.success();
    }


    @PutMapping("/updateById")
    public Result updateById(@RequestBody Blog blog) {
        blogService.updateById(blog);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(Blog blog) {
        List<Blog> list = blogService.selectAll(blog);
        return Result.success(list);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable("id") Integer id){
        List<Blog> list = blogService.selectById(id);
        return Result.success(list);
    }

    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable("userId") Integer id,
                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                 @RequestParam(defaultValue = "10") Integer pageSize){
        PageInfo<Blog> pageInfo = blogService.selectByUserId(id, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/selectByTitle")
    public Result selectByTitle(
            @RequestParam(required = false) String title,  // required=false 表示 title 可选（不传则查询所有）
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        // 调用服务层方法，传入标题、页码、每页数量
        PageInfo<Blog> pageInfo = blogService.selectByTitle(title, pageNum, pageSize);
        return Result.success(pageInfo);
    }


    @GetMapping("/selectPage")
    public Result selectPage(Blog blog,
                             @RequestParam (defaultValue = "1") Integer pageNum,
                             @RequestParam (defaultValue = "10")Integer pageSize){
        PageInfo<Blog> pageInfo = blogService.selectPage(blog,pageNum,pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/selectByCategory")
    public Result selectByCategory(
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        // 调用服务层方法（返回 PageInfo 对象）
        PageInfo<Blog> blogPage = blogService.selectByCategory(categoryId, page, pageSize);

        // 返回结果（确保 blogPage 类型与实际一致）
        return Result.success(blogPage);
    }


}
