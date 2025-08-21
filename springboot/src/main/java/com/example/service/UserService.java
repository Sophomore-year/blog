package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    public void add(User user) {
        String username = user.getUsername();
        User dbUser = userMapper.selectByUserName(username);
        if(dbUser != null){
            throw new CustomException("500","账号已存在，请跟换账号");
        }
        if (StrUtil.isBlank(user.getPassword())) {
            user.setPassword("123");
        }
        user.setRole("USER");
        userMapper.insert(user);
    }

    public void deleteById(Integer id) {
        userMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids){
            userMapper.deleteById(id);
        }
    }


    public void update(User user) {
        userMapper.updateById(user);
    }

    public List<User> selectAll(User user) {
        return userMapper.selectAll(user);
    }

    public List<User> selectById(Integer id) {
        return userMapper.selectById(id);
    }



    public PageInfo<User> selectPage(User user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<User> list = userMapper.selectAll(user);
        return PageInfo.of(list);
    }

    public User login(Account account) {
        String username = account.getUsername();

        User dpUser = userMapper.selectByUserName(username);
        if(dpUser == null){
            throw new CustomException("500","账号不存在");
        }

        String password = account.getPassword();
        if (!dpUser.getPassword().equals(password)) {
            throw new CustomException("500","账号或密码错误");
        }
        return dpUser;
    }

    public void register(User user) {
        this.add(user);
    }
}
