package com.example.mapper;

import com.example.entity.Admin;
import com.example.entity.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AdminMapper {

    List<Admin> selectAll(Admin admin);

    @Select("select * from admin where id = #{id}")
    List<Admin> selectById(Integer id);

    void insert(Admin admin);

    void updateById(Admin admin);

    @Delete("delete from admin where id=#{id}")
    void deleteById(Integer id);


    @Select("select * from admin where username = #{username}")
    Admin selectByAdminName(String username);

}
