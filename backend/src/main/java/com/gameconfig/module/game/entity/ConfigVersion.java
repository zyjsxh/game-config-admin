package com.gameconfig.module.game.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 角色配置版本快照 */
@Data
@TableName("config_version")
public class ConfigVersion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long characterId;
    private Integer versionNo;
    /** JSON：{baseAttributes:[{attributeCode,baseValue}], growthBindings:[{attributeCode,curveId}]} */
    private String snapshot;
    private String operator;
    private String remark;
    private LocalDateTime createdAt;
}
