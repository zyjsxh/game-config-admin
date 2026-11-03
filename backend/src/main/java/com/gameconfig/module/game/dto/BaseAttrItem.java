package com.gameconfig.module.game.dto;

import lombok.Data;

import java.math.BigDecimal;

/** 角色配置中的初始属性项 */
@Data
public class BaseAttrItem {
    private String attributeCode;
    private BigDecimal baseValue;
}
