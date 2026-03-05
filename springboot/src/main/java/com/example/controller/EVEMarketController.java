package com.example.controller;

import com.example.common.Result;
import com.example.schedule.EVEMarketSyncJob;
import com.example.entity.EVEMarketOrder;
import com.example.entity.EVEMarketPriceSummary;
import com.example.service.EVEMarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eve-market")
@CrossOrigin(origins = "*")
public class EVEMarketController {

    @Autowired
    private EVEMarketService eveMarketService;

    /**
     * 获取物品市场价格汇总（包含前5个买单/卖单）
     * GET /api/eve-market/price/{typeId}
     */
    @GetMapping("/price/{typeId}")
    public Result getMarketPrice(@PathVariable Long typeId) {
        EVEMarketPriceSummary summary = eveMarketService.getMarketPriceSummary(typeId);
        return Result.success(summary);
    }

    /**
     * 获取卖单列表（全部）
     * GET /api/eve-market/sell/{typeId}
     */
    @GetMapping("/sell/{typeId}")
    public Result getSellOrders(@PathVariable Long typeId) {
        List<EVEMarketOrder> orders = eveMarketService.getSellOrders(typeId);
        return Result.success(orders);
    }

    /**
     * 获取买单列表（全部）
     * GET /api/eve-market/buy/{typeId}
     */
    @GetMapping("/buy/{typeId}")
    public Result getBuyOrders(@PathVariable Long typeId) {
        List<EVEMarketOrder> orders = eveMarketService.getBuyOrders(typeId);
        return Result.success(orders);
    }

    @Autowired
    private EVEMarketSyncJob syncTask;

    /**
     * 搜索物品
     * GET /api/eve-market/search?keyword=xxx
     */
    @GetMapping("/search")
    public Result searchItems(@RequestParam String keyword) {
        // 使用新的搜索方法（自动同步）
        List<EVEMarketOrder> items = eveMarketService.searchOrSyncItems(keyword);
        return Result.success(items);
    }

    /**
     * 获取完整市场数据（买单+卖单+统计）
     * GET /api/eve-market/detail/{typeId}
     */
    @GetMapping("/detail/{typeId}")
    public Result getMarketDetail(@PathVariable Long typeId) {
        Map<String, Object> result = new HashMap<>();

        // 统计信息
        EVEMarketPriceSummary summary = eveMarketService.getMarketPriceSummary(typeId);
        result.put("summary", summary);

        // 全部卖单
        List<EVEMarketOrder> sellOrders = eveMarketService.getSellOrders(typeId);
        result.put("sellOrders", sellOrders);

        // 全部买单
        List<EVEMarketOrder> buyOrders = eveMarketService.getBuyOrders(typeId);
        result.put("buyOrders", buyOrders);

        return Result.success(result);
    }

    @Autowired
    private EVEMarketSyncJob marketSyncJob;

    /**
     * 手动触发指定物品的市场数据更新
     * POST /api/eve-market/sync/{typeId}
     */
    @PostMapping("/sync/{typeId}")
    public Result syncMarketData(@PathVariable Long typeId) {
        try {
            marketSyncJob.manualSync(typeId);
            return Result.success("同步成功");
        } catch (Exception e) {
            return Result.error("同步失败: " + e.getMessage());
        }
    }
}