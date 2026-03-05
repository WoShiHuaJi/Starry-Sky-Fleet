package com.example.schedule;  // 修改包名

import com.example.entity.EVEMarketOrder;
import com.example.mapper.EVEMarketMapper;
import com.example.service.EVEESIApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class EVEMarketSyncJob {

    // 内存中记录被请求过的物品 ID
    private static final Set<Long> requestedTypeIds = ConcurrentHashMap.newKeySet();

    @Autowired
    private EVEESIApiService esiApiService;

    @Autowired
    private EVEMarketMapper eveMarketMapper;

    /**
     * 添加被请求的物品 ID
     */
    public static void addRequestedTypeId(Long typeId) {
        requestedTypeIds.add(typeId);
    }

    /**
     * 每天凌晨 3 点执行更新
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void syncMarketData() {
        log.info("开始同步 EVE 市场数据，共 {} 个物品", requestedTypeIds.size());

        for (Long typeId : requestedTypeIds) {
            try {
                syncSingleType(typeId);
                Thread.sleep(500);  // 避免请求过快
            } catch (Exception e) {
                log.error("同步物品 {} 失败: {}", typeId, e.getMessage());
            }
        }

        log.info("EVE 市场数据同步完成");
    }

    /**
     * 同步单个物品的市场数据
     */
    public void syncSingleType(Long typeId) {
        List<EVEMarketOrder> newOrders = esiApiService.fetchMarketOrdersFromESI(typeId);

        if (newOrders.isEmpty()) {
            log.warn("物品 {} 没有获取到订单数据", typeId);
            return;
        }

        // 删除旧数据
        eveMarketMapper.deleteOrdersByTypeId(typeId);

        // 插入新数据
        for (EVEMarketOrder order : newOrders) {
            eveMarketMapper.insertOrder(order);
        }

        log.info("物品 {} 同步完成，共 {} 条订单", typeId, newOrders.size());
    }

    /**
     * 手动触发更新
     */
    public void manualSync(Long typeId) {
        syncSingleType(typeId);
        addRequestedTypeId(typeId);
    }
}