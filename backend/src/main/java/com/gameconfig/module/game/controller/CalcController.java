package com.gameconfig.module.game.controller;

import com.gameconfig.common.Result;
import com.gameconfig.module.game.dto.CalcPreviewRequest;
import com.gameconfig.module.game.service.CalcService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 数值预览：角色 × 等级区间 → 每级属性值 */
@RestController
@RequestMapping("/api/calc")
@RequiredArgsConstructor
public class CalcController {

    private final CalcService calcService;

    @PostMapping("/preview")
    public Result<List<Map<String, Object>>> preview(@Valid @RequestBody CalcPreviewRequest req) {
        return Result.ok(calcService.preview(req.getCharacterId(), req.getMinLevel(), req.getMaxLevel()));
    }
}
