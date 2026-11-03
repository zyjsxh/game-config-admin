package com.gameconfig.module.game.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/** 角色 1 级初始属性（白值） */
@Data
@TableName("character_base_attribute")
public class CharacterBaseAttribute {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long characterId;
    private String attributeCode;
    private BigDecimal baseValue;
}
