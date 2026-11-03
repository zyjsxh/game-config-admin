package com.gameconfig.module.game.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 数值预览请求 */
@Data
public class CalcPreviewRequest {
    @NotNull(message = "角色ID不能为空")
    private Long characterId;
    @Min(1)
    private int minLevel = 1;
    @Min(2)
    @Max(1000)
    private int maxLevel = 100;
}
