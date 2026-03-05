package com.example.mapper;

import com.example.entity.EVEMarketOrder;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Repository
public interface EVEMarketMapper {

    /**
     * 通过物品名称查询物品ID（支持模糊匹配）
     */
    Long selectTypeIdByName(@Param("typeName") String typeName);

    /**
     * 插入或更新物品信息
     */
    int insertOrUpdateInvType(@Param("typeId") Long typeId,
                              @Param("typeName") String typeName,
                              @Param("volume") Float volume);

    // 删除指定物品的所有订单
    int deleteOrdersByTypeId(@Param("typeId") Long typeId);

    // 插入单条订单
    int insertOrder(EVEMarketOrder order);


    List<EVEMarketOrder> selectSellOrdersByTypeId(@Param("typeId") Long typeId,
                                                  @Param("systemId") Integer systemId);

    List<EVEMarketOrder> selectBuyOrdersByTypeId(@Param("typeId") Long typeId,
                                                 @Param("systemId") Integer systemId);

    BigDecimal selectMaxBuyPrice(@Param("typeId") Long typeId,
                                 @Param("systemId") Integer systemId);

    BigDecimal selectMinSellPrice(@Param("typeId") Long typeId,
                                  @Param("systemId") Integer systemId);

    // 改为返回 Map
    Map<String, Object> selectBuyOrderSummary(@Param("typeId") Long typeId,
                                              @Param("systemId") Integer systemId);

    Map<String, Object> selectSellOrderSummary(@Param("typeId") Long typeId,
                                               @Param("systemId") Integer systemId);

    List<EVEMarketOrder> searchTypesByName(@Param("typeName") String typeName);


}