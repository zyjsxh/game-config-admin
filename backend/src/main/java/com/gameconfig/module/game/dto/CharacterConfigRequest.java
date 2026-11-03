package com.gameconfig.module.game.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/** 保存角色聚合配置的请求体 */
@Data
public class CharacterConfigRequest {
    @NotEmpty(message = "初始属性不能为空")
    private List<BaseAttrItem> baseAttributes;
    @NotEmpty(message = "成长绑定不能为空")
    private List<GrowthBindItem> growthBindings;
}
