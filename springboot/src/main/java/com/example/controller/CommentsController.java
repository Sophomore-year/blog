package com.example.controller;

import com.example.common.Result;
import com.example.entity.Blog;
import com.example.entity.Comments;
import com.example.service.CommentsService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comments")
public class CommentsController {
    @Resource
    private CommentsService commentsService;

    @PostMapping("/add")
    public Result add(@RequestBody Comments comments) {
        commentsService.add(comments);
        return Result.success();
    }


    @DeleteMapping("/deleteById/{id}")
    public Result deleteById(@PathVariable Integer id){
        commentsService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        commentsService.deleteBatch(ids);
        return Result.success();
    }


    @PutMapping("/updateById")
    public Result updateById(@RequestBody Comments comments) {
        commentsService.updateById(comments);
        return Result.success();
    }


    @GetMapping("/selectAll")
    public Result selectAll(Comments comments) {
        List<Comments> list = commentsService.selectAll(comments);
        return Result.success(list);
    }


    @GetMapping("/selectPage")
    public Result selectPage(Comments comments,
                             @RequestParam (defaultValue = "1") Integer pageNum,
                             @RequestParam (defaultValue = "10")Integer pageSize){
        PageInfo<Comments> pageInfo = commentsService.selectPage(comments,pageNum,pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/selectAllByBlogId/{id}")
    public Result selectAllByBlogId(@PathVariable Integer id){
        List<Comments> comments = commentsService.selectAllByBlogId(id);
        return Result.success(comments);
    }

    @GetMapping("/selectAllByUserId/{userId}")
    public Result selectAllByUserId(@PathVariable("userId") Integer id,
                                    @RequestParam (defaultValue = "1") Integer pageNum,
                                    @RequestParam (defaultValue = "10")Integer pageSize){
        PageInfo<Comments> pageInfo = commentsService.selectAllByUserId(id,pageNum,pageSize);
        return Result.success(pageInfo);
    }



}
