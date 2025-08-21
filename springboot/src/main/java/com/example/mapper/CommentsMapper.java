package com.example.mapper;


import com.example.entity.Comments;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

public interface CommentsMapper {

    List<Comments> selectAllByBlogId(Integer id);



    void insert(Comments comments);

    List<Comments> selectAll(Comments comments);

    void updateById(Comments comments);

    @Delete("delete from comments where id=#{id}")
    void deleteById(Integer id);

    List<Comments> selectAllByUserId(Integer id);
}
