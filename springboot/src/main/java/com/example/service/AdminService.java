package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.exception.CustomException;
import com.example.mapper.AdminMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {
    @Resource
    private AdminMapper adminMapper;

    public void add(Admin admin) {
        String username = admin.getUsername();
        Admin dbAdmin = adminMapper.selectByAdminName(username);
        if(dbAdmin != null){
            throw new CustomException("500","账号已存在，请跟换账号");
        }
        if (StrUtil.isBlank(admin.getPassword())) {
            admin.setPassword("admin");
        }
        admin.setRole("ADMIN");
        adminMapper.insert(admin);
    }

    public void deleteById(Integer id) {
        adminMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids){
            adminMapper.deleteById(id);
        }
    }


    public void update(Admin admin) {
        adminMapper.updateById(admin);
    }

    public List<Admin> selectAll(Admin admin) {
        return adminMapper.selectAll(admin);
    }

    public List<Admin> selectById(Integer id) {
        return adminMapper.selectById(id);
    }



    public PageInfo<Admin> selectPage(Admin admin, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Admin> list = adminMapper.selectAll(admin);
        return PageInfo.of(list);
    }

    public Admin login(Account account) {
        String username = account.getUsername();

        Admin dpAdmin = adminMapper.selectByAdminName(username);
        if(dpAdmin == null){
            throw new CustomException("500","账号不存在");
        }

        String password = account.getPassword();
        if (!dpAdmin.getPassword().equals(password)) {
            throw new CustomException("500","账号或密码错误");
        }
        return dpAdmin;
    }

}
