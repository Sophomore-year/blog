package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Blog;
import com.example.mapper.BlogMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlogService {
    @Resource
    private BlogMapper blogMapper;

    public void add(Blog blog) {
        blog.setCreateTime(DateUtil.now());
        blogMapper.insert(blog);
    }

    public void deleteById(Integer id) {
        blogMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids){
            blogMapper.deleteById(id);
        }
    }


    public void updateById(Blog blog) {
        blogMapper.updateById(blog);
    }

    public List<Blog> selectAll(Blog blog) {
        return blogMapper.selectAll(blog);
    }

    public List<Blog> selectById(Integer id) {
        return blogMapper.selectById(id);
    }

    public PageInfo<Blog> selectPage(Blog blog, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Blog> list = blogMapper.selectAll(blog);
        return PageInfo.of(list);
    }

    public PageInfo<Blog> selectByCategory(Long categoryId, Integer page, Integer pageSize) {
        // 开启分页，参数为当前页码和每页显示数量
        PageHelper.startPage(page, pageSize);

        // 查询指定分类下的所有博客
        List<Blog> blogList = blogMapper.selectByCategoryId(categoryId);

        // 将查询结果封装为PageInfo对象，提供丰富的分页信息
        return new PageInfo<>(blogList);
    }

    public PageInfo<Blog> selectByUserId(Integer id, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Blog> list = blogMapper.selectByUserId(id);
        return PageInfo.of(list);
    }


    public PageInfo<Blog> selectByTitle(String title, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);

        List<Blog> blogList = blogMapper.selectByTitle(title);
        return new PageInfo<>(blogList);
    }



}
