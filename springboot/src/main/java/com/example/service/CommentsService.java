package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Blog;
import com.example.entity.Comments;
import com.example.mapper.CommentsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentsService {
    @Resource
    private CommentsMapper commentsMapper;

    public void add(Comments comments) {
        comments.setCreateTime(DateUtil.now());
        commentsMapper.insert(comments);
    }

    public void updateById(Comments comments) {
        commentsMapper.updateById(comments);
    }
    public List<Comments> selectAll(Comments comments) {
        return commentsMapper.selectAll(comments);
    }

    public List<Comments> selectAllByBlogId(Integer id) {
        return commentsMapper.selectAllByBlogId(id);
    }




    public PageInfo<Comments> selectPage(Comments comments, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Comments> list = commentsMapper.selectAll(comments);
        return PageInfo.of(list);
    }


    public void deleteById(Integer id) {
        commentsMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids){
            commentsMapper.deleteById(id);
        }
    }

    public PageInfo<Comments> selectAllByUserId(Integer id, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Comments> list = commentsMapper.selectAllByUserId(id);
        return PageInfo.of(list);
    }
}
