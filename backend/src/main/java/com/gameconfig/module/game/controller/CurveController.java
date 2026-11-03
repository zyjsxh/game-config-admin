package com.gameconfig.module.game.controller;

import com.gameconfig.common.Result;
import com.gameconfig.module.game.entity.GrowthCurve;
import com.gameconfig.module.game.service.CurveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/curves")
@RequiredArgsConstructor
public class CurveController {

    private final CurveService curveService;

    @GetMapping
    public Result<List<GrowthCurve>> list() {
        return Result.ok(curveService.list());
    }

    @GetMapping("/{id}")
    public Result<GrowthCurve> detail(@PathVariable Long id) {
        return Result.ok(curveService.getById(id));
    }

    @PostMapping
    public Result<Boolean> create(@Valid @RequestBody GrowthCurve curve) {
        return Result.ok(curveService.save(curve));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @Valid @RequestBody GrowthCurve curve) {
        curve.setId(id);
        return Result.ok(curveService.updateById(curve));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.ok(curveService.removeById(id));
    }

    /** 曲线采样预览：GET /api/curves/1/sample?base=1000&minLevel=1&maxLevel=100 */
    @GetMapping("/{id}/sample")
    public Result<Map<String, Object>> sample(@PathVariable Long id,
                                              @RequestParam(defaultValue = "100") double base,
                                              @RequestParam(defaultValue = "1") int minLevel,
                                              @RequestParam(defaultValue = "100") int maxLevel) {
        return Result.ok(curveService.sample(id, base, minLevel, maxLevel));
    }
}
