package com.example.service.impl;

import com.example.entity.EVEMarketOrder;
import com.example.entity.EVEMarketPriceSummary;
import com.example.mapper.EVEMarketMapper;
import com.example.schedule.EVEMarketSyncJob;
import com.example.service.EVEESIApiService;
import com.example.service.EVEMarketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EVEMarketServiceImpl implements EVEMarketService {

    private static final Integer JITA_SYSTEM_ID = 30000142;

    @Autowired
    private EVEMarketMapper eveMarketMapper;

    @Override
    public EVEMarketPriceSummary getMarketPriceSummary(Long typeId) {
        // 获取买单统计（Map）
        Map<String, Object> buySummaryMap = eveMarketMapper.selectBuyOrderSummary(typeId, JITA_SYSTEM_ID);
        // 获取卖单统计（Map）
        Map<String, Object> sellSummaryMap = eveMarketMapper.selectSellOrderSummary(typeId, JITA_SYSTEM_ID);

        // 获取前5个买单和卖单
        List<EVEMarketOrder> topBuyOrders = eveMarketMapper.selectBuyOrdersByTypeId(typeId, JITA_SYSTEM_ID);
        List<EVEMarketOrder> topSellOrders = eveMarketMapper.selectSellOrdersByTypeId(typeId, JITA_SYSTEM_ID);

        // 限制返回前5条
        if (topBuyOrders.size() > 5) {
            topBuyOrders = topBuyOrders.subList(0, 5);
        }
        if (topSellOrders.size() > 5) {
            topSellOrders = topSellOrders.subList(0, 5);
        }

        // 从Map中提取数据
        Long buyOrderCount = buySummaryMap != null ?
                ((Number) buySummaryMap.get("buyOrderCount")).longValue() : 0L;
        Long buyVolumeTotal = buySummaryMap != null ?
                ((Number) buySummaryMap.get("buyVolumeTotal")).longValue() : 0L;
        BigDecimal maxBuy = buySummaryMap != null && buySummaryMap.get("maxBuyPrice") != null ?
                new BigDecimal(buySummaryMap.get("maxBuyPrice").toString()) : BigDecimal.ZERO;

        Long sellOrderCount = sellSummaryMap != null ?
                ((Number) sellSummaryMap.get("sellOrderCount")).longValue() : 0L;
        Long sellVolumeTotal = sellSummaryMap != null ?
                ((Number) sellSummaryMap.get("sellVolumeTotal")).longValue() : 0L;
        BigDecimal minSell = sellSummaryMap != null && sellSummaryMap.get("minSellPrice") != null ?
                new BigDecimal(sellSummaryMap.get("minSellPrice").toString()) : BigDecimal.ZERO;

        // 计算中间价
        BigDecimal midPrice = BigDecimal.ZERO;
        if (maxBuy.compareTo(BigDecimal.ZERO) > 0 && minSell.compareTo(BigDecimal.ZERO) > 0) {
            midPrice = maxBuy.add(minSell).divide(BigDecimal.valueOf(2), 4, RoundingMode.HALF_UP);
        }

        // 获取物品名称
        String typeName = null;
        if (!topSellOrders.isEmpty()) {
            typeName = topSellOrders.get(0).getTypeName();
        } else if (!topBuyOrders.isEmpty()) {
            typeName = topBuyOrders.get(0).getTypeName();
        }

        // 使用 setter 构建对象（不使用 @Builder）
        EVEMarketPriceSummary summary = new EVEMarketPriceSummary();
        summary.setTypeId(typeId);
        summary.setTypeName(typeName);
        summary.setMaxBuyPrice(maxBuy);
        summary.setMinSellPrice(minSell);
        summary.setMidPrice(midPrice);
        summary.setBuyOrderCount(buyOrderCount);
        summary.setSellOrderCount(sellOrderCount);
        summary.setBuyVolumeTotal(buyVolumeTotal);
        summary.setSellVolumeTotal(sellVolumeTotal);
        summary.setTopBuyOrders(topBuyOrders);
        summary.setTopSellOrders(topSellOrders);

        return summary;
    }

    @Override
    public List<EVEMarketOrder> getSellOrders(Long typeId) {
        return eveMarketMapper.selectSellOrdersByTypeId(typeId, JITA_SYSTEM_ID);
    }

    @Override
    public List<EVEMarketOrder> getBuyOrders(Long typeId) {
        return eveMarketMapper.selectBuyOrdersByTypeId(typeId, JITA_SYSTEM_ID);
    }

    @Override
    public List<EVEMarketOrder> searchItems(String keyword) {
        return eveMarketMapper.searchTypesByName(keyword);
    }

    @Autowired
    private EVEMarketSyncJob marketSyncJob;

    @Autowired
    private EVEESIApiService esiApiService;

    @Override
    public List<EVEMarketOrder> searchOrSyncItems(String keyword) {
        // 1. 先尝试从数据库搜索订单
        List<EVEMarketOrder> items = eveMarketMapper.searchTypesByName(keyword);
        if (!items.isEmpty()) {
            return items;
        }

        log.info("数据库未找到 '{}', 尝试从 ESI 同步", keyword);

        try {
            Long typeId = null;
            String typeName = null;

            // 2. 尝试解析为数字（物品ID）
            try {
                typeId = Long.parseLong(keyword);
                log.info("输入为物品ID: {}", typeId);
                // 从 ESI 获取名称
                typeName = esiApiService.fetchTypeNameFromESI(typeId);
            } catch (NumberFormatException e) {
                // 3. 不是数字，从本地 inv_types 表查询
                log.info("输入为物品名称，查询本地数据库...");
                typeId = eveMarketMapper.selectTypeIdByName(keyword);

                if (typeId != null) {
                    log.info("本地找到物品ID: {}", typeId);
                    typeName = keyword;
                }
            }

            if (typeId == null) {
                log.warn("无法找到物品: {}", keyword);
                return items;
            }

            // 4. 如果 ESI 没查到名称，使用输入的关键词
            if (typeName == null) {
                typeName = keyword;
            }

            // 5. 保存/更新物品信息到 inv_types
            eveMarketMapper.insertOrUpdateInvType(typeId, typeName, 0.01f);

            // 6. 从 ESI 同步市场订单
            log.info("开始从 ESI 同步市场订单，typeId={}", typeId);
            marketSyncJob.manualSync(typeId);

            // 7. 重新查询数据库获取最新数据
            items = eveMarketMapper.searchTypesByName(typeName);

            // 如果还是空（ESI 也没有订单），返回物品基本信息
            if (items.isEmpty()) {
                EVEMarketOrder order = new EVEMarketOrder();
                order.setTypeId(typeId);
                order.setTypeName(typeName);
                order.setVolume(0.01f);
                items.add(order);
            }

        } catch (Exception e) {
            log.error("从 ESI 同步失败: {}", e.getMessage(), e);
        }

        return items;
    }
}