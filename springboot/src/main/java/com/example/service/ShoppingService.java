package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Market;
import com.example.entity.Shopping;
import com.example.mapper.MarketMapper;
import com.example.mapper.ShoppingMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShoppingService {
    @Resource
    ShoppingMapper shoppingMapper;
    @Resource
    MarketMapper marketMapper;

    public void add(Shopping shopping) {
        shopping.setStatus("待处理");
        shopping.setTime(DateUtil.now());
        shoppingMapper.insert(shopping);
//        物品减少
        Market market = marketMapper.selectById(shopping.getMarketId());
        if (ObjectUtil.isNotEmpty(market)) {
            market.setNum(market.getNum() - 1);
            marketMapper.updateById(market);
        }
    }

    public void update(Shopping shopping) {
        shoppingMapper.updateById(shopping);
        Account currentUser = TokenUtils.getCurrentUser();
        if ("ADMIN".equals(currentUser.getRole()) && "被驳回".equals(shopping.getStatus())){
//            订单返还
            Market market = marketMapper.selectById(shopping.getMarketId());
            if (ObjectUtil.isNotEmpty(market)) {
                market.setNum(market.getNum() + 1);
                marketMapper.updateById(market);
            }
        }
    }

    public void deleteById(Integer id) {
        shoppingMapper.deleteById(id);
    }

    public List<Shopping>selectAll(Shopping shopping) {
        return shoppingMapper.selectAll(shopping);
    }

    public PageInfo<Shopping> selectPage(Integer pageNum, Integer pageSize,Shopping shopping) {
        Account currentUser = TokenUtils.getCurrentUser();
        if ("USER".equals(currentUser.getRole())){
            shopping.setUserId(currentUser.getId());
        }
//        开启分页查询
        PageHelper.startPage(pageNum,pageSize);
        List<Shopping> shoppingList = shoppingMapper.selectAll(shopping);
        return PageInfo.of(shoppingList);
    }
}
