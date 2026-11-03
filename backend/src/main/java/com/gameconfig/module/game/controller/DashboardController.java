package com.gameconfig.module.game.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gameconfig.common.Result;
import com.gameconfig.module.game.entity.AttributeDef;
import com.gameconfig.module.game.entity.ConfigVersion;
import com.gameconfig.module.game.entity.FormulaDef;
import com.gameconfig.module.game.entity.GameCharacter;
import com.gameconfig.module.game.entity.GrowthCurve;
import com.gameconfig.module.game.mapper.AttributeDefMapper;
import com.gameconfig.module.game.mapper.ConfigVersionMapper;
import com.gameconfig.module.game.mapper.FormulaDefMapper;
import com.gameconfig.module.game.mapper.GameCharacterMapper;
import com.gameconfig.module.game.mapper.GrowthCurveMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 仪表盘统计数据 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final GameCharacterMapper characterMapper;
    private final AttributeDefMapper attributeMapper;
    private final GrowthCurveMapper curveMapper;
    private final FormulaDefMapper formulaMapper;
    private final ConfigVersionMapper versionMapper;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("characterCount", characterMapper.selectCount(null));
        stats.put("attributeCount", attributeMapper.selectCount(null));
        stats.put("curveCount", curveMapper.selectCount(null));
        stats.put("formulaCount", formulaMapper.selectCount(null));

        // 最近 8 条版本动态，附角色名
        List<ConfigVersion> recent = versionMapper.selectList(
                new LambdaQueryWrapper<ConfigVersion>()
                        .orderByDesc(ConfigVersion::getId)
                        .last("limit 8"));
        List<Long> charIds = recent.stream().map(ConfigVersion::getCharacterId).distinct().toList();
        Map<Long, String> nameMap = charIds.isEmpty() ? Map.of()
                : characterMapper.selectBatchIds(charIds).stream()
                        .collect(Collectors.toMap(GameCharacter::getId, GameCharacter::getName));
        List<Map<String, Object>> feed = recent.stream().map(v -> Map.<String, Object>of(
                "id", v.getId(),
                "characterName", nameMap.getOrDefault(v.getCharacterId(), "未知角色"),
                "versionNo", v.getVersionNo(),
                "remark", v.getRemark() == null ? "" : v.getRemark(),
                "operator", v.getOperator() == null ? "" : v.getOperator(),
                "createdAt", v.getCreatedAt().toString()
        )).collect(Collectors.toList());
        stats.put("recentVersions", feed);

        return Result.ok(stats);
    }
}
