package com.example.entity;

import lombok.Data;

@Data
public class EVEInvType {

    /** 物品ID */
    private Long typeId;

    /** 物品名称 */
    private String typeName;

    /** 分组ID */
    private Integer groupId;

    /** 市场分组ID */
    private Integer marketGroupId;

    /** 体积 */
    private Float volume;

    /** 图标文件名 */
    private String iconFilename;
}