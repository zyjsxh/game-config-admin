package com.gameconfig.module.game.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成长曲线
 * type:
 *  LINEAR    线性  v = base + a*(lv-1)                       params={"a":..}
 *  EXP       指数  v = base * a^(lv-1)                       params={"a":..}
 *  POLY      幂次  v = base * lv^a                           params={"a":..}
 *  PIECEWISE 分段  params=[{"maxLv":10,"a":..},...]
 *  FORMULA   公式  绑定 formula_def.code，表达式内可用 lv,base 与 params
 */
@Data
@TableName("growth_curve")
public class GrowthCurve {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String type;
    /** JSON 字符串，由 Service 层负责解析 */
    private String params;
    private String formulaCode;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
