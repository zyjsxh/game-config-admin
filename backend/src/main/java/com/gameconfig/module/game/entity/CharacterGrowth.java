package com.gameconfig.module.game.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/** 角色属性 -> 成长曲线 绑定 */
@Data
@TableName("character_growth")
public class CharacterGrowth {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long characterId;
    private String attributeCode;
    private Long curveId;
}
