package com.gameconfig.module.game.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 公式定义（Aviator 表达式） */
@Data
@TableName("formula_def")
public class FormulaDef {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private String name;
    private String expression;
    private String variables;
    private Integer enabled;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
