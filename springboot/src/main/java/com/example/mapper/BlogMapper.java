package com.example.mapper;

import com.example.entity.Blog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface BlogMapper {

    List<Blog> selectAll(Blog blog);

    @Select("select blog.*, user.id as userId ,user.name as userName " +
            "from blog " +
            "left join user on blog.user_id = user.id " +
            "where blog.id = #{id}")
    List<Blog> selectById(Integer id);

    void insert(Blog blog);

    void updateById(Blog blog);

    @Delete("delete from blog where id=#{id}")
    void deleteById(Integer id);



    List<Blog> selectByCategoryId(Long categoryId);


    List<Blog> selectByTitle(String title);

    @Select("select blog.*, user.id as userId " +
            "from blog " +
            "left join user on blog.user_id = user.id " +
            "where user.id = #{id}")
    List<Blog> selectByUserId(Integer id);
}
