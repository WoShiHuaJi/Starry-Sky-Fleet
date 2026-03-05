package com.example.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EVEMarketPriceSummary {

    private Long typeId;
    private String typeName;
    private BigDecimal maxBuyPrice;
    private BigDecimal minSellPrice;
    private BigDecimal midPrice;
    private Long buyOrderCount;
    private Long sellOrderCount;
    private Long buyVolumeTotal;
    private Long sellVolumeTotal;
    private List<EVEMarketOrder> topBuyOrders;
    private List<EVEMarketOrder> topSellOrders;
}