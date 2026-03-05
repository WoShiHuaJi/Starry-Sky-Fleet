package com.example.mapper;

import com.example.entity.Shopping;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

public interface ShoppingMapper {
    List<Shopping> selectAll(Shopping shopping);

    void insert(Shopping shopping);

    void updateById(Shopping shopping);

    @Delete("delete from `shopping` where id = #{id}")
    void deleteById(Integer id);

}
