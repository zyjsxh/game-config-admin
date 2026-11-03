package com.gameconfig.module.game.controller;

import com.gameconfig.common.Result;
import com.gameconfig.module.game.entity.FormulaDef;
import com.gameconfig.module.game.service.FormulaService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/formulas")
@RequiredArgsConstructor
public class FormulaController {

    private final FormulaService formulaService;

    @GetMapping
    public Result<List<FormulaDef>> list() {
        return Result.ok(formulaService.list());
    }

    @GetMapping("/{id}")
    public Result<FormulaDef> detail(@PathVariable Long id) {
        return Result.ok(formulaService.getById(id));
    }

    @PostMapping
    public Result<Boolean> create(@Valid @RequestBody FormulaDef def) {
        return Result.ok(formulaService.save(def));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @Valid @RequestBody FormulaDef def) {
        def.setId(id);
        return Result.ok(formulaService.updateById(def));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.ok(formulaService.removeById(id));
    }

    /** 公式试算 */
    @Data
    public static class TestRequest {
        private String expression;
        private Map<String, Object> variables;
    }

    @PostMapping("/test")
    public Result<Object> test(@RequestBody TestRequest req) {
        return Result.ok(formulaService.test(req.getExpression(), req.getVariables()));
    }
}
