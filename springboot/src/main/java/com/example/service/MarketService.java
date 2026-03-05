package com.example.service;


import com.example.entity.Market;
import com.example.mapper.MarketMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarketService {
    @Resource
    MarketMapper marketMapper;

    public void add(Market market) {
        marketMapper.insert(market);
    }

    public void update(Market market) {
        marketMapper.updateById(market);
    }

    public void deleteById(Integer id) {
        marketMapper.deleteById(id);
    }

    public List<Market>selectAll(Market market) {
        return marketMapper.selectAll(market);
    }

    public PageInfo<Market> selectPage(Integer pageNum, Integer pageSize,Market market) {
//        开启分页查询
        PageHelper.startPage(pageNum,pageSize);
        List<Market> marketList = marketMapper.selectAll(market);
        return PageInfo.of(marketList);
    }
}
