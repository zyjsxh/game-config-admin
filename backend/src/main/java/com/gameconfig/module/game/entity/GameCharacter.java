package com.gameconfig.module.game.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 游戏角色 */
@Data
@TableName("game_character")
public class GameCharacter {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private String name;
    private String profession;
    /** 性别 */
    private String gender;
    /** 武器 */
    private String weapon;
    /** 稀有度 1~5 */
    private Integer rarity;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
