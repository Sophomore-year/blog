package com.example.mapper;

import com.example.entity.Announcement;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AnnouncementMapper {

    List<Announcement> selectAll(Announcement announcement);

    @Select("select * from announcement where id = #{id}")
    List<Announcement> selectById(Integer id);

    void insert(Announcement announcement);

    void updateById(Announcement announcement);

    @Delete("delete from announcement where id=#{id}")
    void deleteById(Integer id);
}
