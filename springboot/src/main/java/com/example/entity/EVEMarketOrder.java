package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EVEMarketOrder {

    /** 订单ID */
    private Long orderId;

    /** 物品类型ID */
    private Long typeId;

    /** 位置ID（空间站） */
    private Long locationId;

    /** 星系ID */
    private Integer systemId;

    /** 价格 */
    private BigDecimal price;

    /** 剩余数量 */
    private Integer volumeRemain;

    /** 总数量 */
    private Integer volumeTotal;

    /** 最小购买量 */
    private Integer minVolume;

    /** 是否买单：1=买单，0=卖单 */
    private Integer isBuyOrder;

    /** 发布日期 */
    private LocalDateTime issued;

    /** 持续时间 */
    private Integer duration;

    /** 订单范围 */
    private String orderRange;

    // 关联字段（非数据库字段）
    /** 物品名称 */
    private String typeName;

    /** 物品体积 */
    private Float volume;

    /** 空间站名称 */
    private String stationName;
}