package com.example.mapper;

import com.example.entity.Market;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface MarketMapper {
    List<Market> selectAll(Market market);

    void insert(Market market);

    void updateById(Market market);

    @Delete("delete from `market` where id = #{id}")
    void deleteById(Integer id);

    @Select("select * from `market` where id = #{id}")
    Market selectById(Integer id);
}
