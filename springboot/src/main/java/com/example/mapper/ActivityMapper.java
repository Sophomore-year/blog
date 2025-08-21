package com.example.mapper;


import com.example.entity.Activity;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

public interface ActivityMapper {

    void insert(Activity activity);

    List<Activity> selectAll(Activity activity);


    void updateById(Activity activity);

    @Delete("delete from activity where id=#{id}")
    void deleteById(Integer id);
}
