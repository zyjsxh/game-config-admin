package com.gameconfig.module.game.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 属性字典：hp/atk/def 等 */
@Data
@TableName("attribute_def")
public class AttributeDef {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private String name;
    /** NUMBER / PERCENT */
    private String dataType;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private Integer sort;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
