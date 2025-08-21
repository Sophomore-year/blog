package com.example.controller;

import com.example.common.Result;
import com.example.entity.BCategory;
import com.example.service.BCategoryService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bcategory")
public class BCategoryController {
    @Resource
    private BCategoryService bcategoryService;

    @PostMapping("/add")
    public Result add(@RequestBody BCategory bcategory) {
        bcategoryService.add(bcategory);
        return Result.success();
    }

    @DeleteMapping("/deleteById/{id}")
    public Result deleteById(@PathVariable Integer id) {
        bcategoryService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        bcategoryService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody BCategory bcategory) {
        bcategoryService.update(bcategory);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(BCategory bcategory) {
        List<BCategory> list = bcategoryService.selectAll(bcategory);
        return Result.success(list);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable("id") Integer id){
        List<BCategory> list = bcategoryService.selectById(id);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(BCategory bcategory,
                             @RequestParam (defaultValue = "1") Integer pageNum,
                             @RequestParam (defaultValue = "10")Integer pageSize){
        PageInfo<BCategory> pageInfo = bcategoryService.selectPage(bcategory,pageNum,pageSize);
        return Result.success(pageInfo);
    }


}
