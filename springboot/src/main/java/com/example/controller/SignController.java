package com.example.controller;

import com.example.common.Result;
import com.example.entity.Sign;
import com.example.service.SignService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sign")
public class SignController {
    @Resource
    private SignService signService;

    @PostMapping("/add")
    public Result add(@RequestBody Sign sign) {
        signService.add(sign);
        return Result.success();
    }

    @DeleteMapping("/deleteById/{id}")
    public Result deleteById(@PathVariable Integer id) {
        signService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        signService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Sign sign) {
        signService.update(sign);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(Sign sign) {
        List<Sign> list = signService.selectAll(sign);
        return Result.success(list);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable("id") Integer id){
        List<Sign> list = signService.selectById(id);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Sign sign,
                             @RequestParam (defaultValue = "1") Integer pageNum,
                             @RequestParam (defaultValue = "10")Integer pageSize){
        PageInfo<Sign> pageInfo = signService.selectPage(sign,pageNum,pageSize);
        return Result.success(pageInfo);
    }


}
