package com.example.mapper;

import com.example.entity.Sign;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SignMapper {

    List<Sign> selectAll(Sign sign);

    @Select("select * from sign where id = #{id}")
    List<Sign> selectById(Integer id);

    void insert(Sign sign);

    void updateById(Sign sign);

    @Delete("delete from sign where id=#{id}")
    void deleteById(Integer id);
}
