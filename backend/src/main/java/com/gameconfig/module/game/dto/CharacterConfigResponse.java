package com.gameconfig.module.game.dto;

import com.gameconfig.module.game.entity.GameCharacter;
import lombok.Data;

import java.util.List;

/** 角色聚合配置：角色信息 + 初始属性 + 成长绑定 */
@Data
public class CharacterConfigResponse {
    private GameCharacter character;
    private List<BaseAttrItem> baseAttributes;
    private List<GrowthBindItem> growthBindings;
}
