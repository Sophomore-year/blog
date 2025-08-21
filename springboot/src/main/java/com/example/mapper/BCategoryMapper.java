package com.example.mapper;

import com.example.entity.BCategory;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface BCategoryMapper {

    List<BCategory> selectAll(BCategory bcategory);

    @Select("select * from bcategory where id = #{id}")
    List<BCategory> selectById(Integer id);

    void insert(BCategory bcategory);

    void updateById(BCategory bcategory);

    @Delete("delete from bcategory where id=#{id}")
    void deleteById(Integer id);
}
