package com.example.service;

import com.example.entity.BCategory;
import com.example.mapper.BCategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BCategoryService {
    @Resource
    private BCategoryMapper bcategoryMapper;

    public void add(BCategory bcategory) {
        bcategoryMapper.insert(bcategory);
    }

    public void deleteById(Integer id) {
        bcategoryMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids){
            bcategoryMapper.deleteById(id);
        }
    }


    public void update(BCategory bcategory) {
        bcategoryMapper.updateById(bcategory);
    }

    public List<BCategory> selectAll(BCategory bcategory) {
        return bcategoryMapper.selectAll(bcategory);
    }

    public List<BCategory> selectById(Integer id) {
        return bcategoryMapper.selectById(id);
    }


    public PageInfo<BCategory> selectPage(BCategory bcategory, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<BCategory> list = bcategoryMapper.selectAll(bcategory);
        return PageInfo.of(list);
    }

}
