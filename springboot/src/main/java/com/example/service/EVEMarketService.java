package com.example.service;

import com.example.entity.EVEMarketOrder;
import com.example.entity.EVEMarketPriceSummary;

import java.util.List;

public interface EVEMarketService {

    /**
     * 获取物品在Jita的市场价格汇总
     */
    EVEMarketPriceSummary getMarketPriceSummary(Long typeId);

    /**
     * 获取卖单列表
     */
    List<EVEMarketOrder> getSellOrders(Long typeId);

    /**
     * 获取买单列表
     */
    List<EVEMarketOrder> getBuyOrders(Long typeId);

    /**
     * 搜索物品
     */
    List<EVEMarketOrder> searchItems(String keyword);

    /**
     * 搜索物品（如果没有则从 ESI 同步）
     */
    List<EVEMarketOrder> searchOrSyncItems(String keyword);
}