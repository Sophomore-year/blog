package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Sign;
import com.example.mapper.SignMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SignService {
    @Resource
    private SignMapper signMapper;

    public void add(Sign sign) {
        sign.setSignTime(DateUtil.now());
        signMapper.insert(sign);
    }

    public void deleteById(Integer id) {
        signMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids){
            signMapper.deleteById(id);
        }
    }


    public void update(Sign sign) {
        signMapper.updateById(sign);
    }

    public List<Sign> selectAll(Sign sign) {
        return signMapper.selectAll(sign);
    }

    public List<Sign> selectById(Integer id) {
        return signMapper.selectById(id);
    }


    public PageInfo<Sign> selectPage(Sign sign, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Sign> list = signMapper.selectAll(sign);
        return PageInfo.of(list);
    }

}
