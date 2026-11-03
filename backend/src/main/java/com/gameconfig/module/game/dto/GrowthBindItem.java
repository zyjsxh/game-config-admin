package com.gameconfig.module.game.dto;

import lombok.Data;

/** 角色配置中的成长绑定项 */
@Data
public class GrowthBindItem {
    private String attributeCode;
    private Long curveId;
}
