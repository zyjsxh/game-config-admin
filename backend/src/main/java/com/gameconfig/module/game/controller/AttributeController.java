package com.gameconfig.module.game.controller;

import com.gameconfig.common.Result;
import com.gameconfig.module.game.entity.AttributeDef;
import com.gameconfig.module.game.service.AttributeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attributes")
@RequiredArgsConstructor
public class AttributeController {

    private final AttributeService attributeService;

    @GetMapping
    public Result<List<AttributeDef>> list() {
        return Result.ok(attributeService.listAll());
    }

    @GetMapping("/{id}")
    public Result<AttributeDef> detail(@PathVariable Long id) {
        return Result.ok(attributeService.getById(id));
    }

    @PostMapping
    public Result<Boolean> create(@Valid @RequestBody AttributeDef def) {
        return Result.ok(attributeService.save(def));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @Valid @RequestBody AttributeDef def) {
        def.setId(id);
        return Result.ok(attributeService.updateById(def));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.ok(attributeService.removeById(id));
    }
}
