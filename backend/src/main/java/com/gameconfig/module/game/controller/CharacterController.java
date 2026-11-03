package com.gameconfig.module.game.controller;

import com.gameconfig.common.Result;
import com.gameconfig.config.JwtInterceptor;
import com.gameconfig.module.game.dto.CharacterConfigRequest;
import com.gameconfig.module.game.dto.CharacterConfigResponse;
import com.gameconfig.module.game.entity.ConfigVersion;
import com.gameconfig.module.game.entity.GameCharacter;
import com.gameconfig.module.game.service.CharacterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/characters")
@RequiredArgsConstructor
public class CharacterController {

    private final CharacterService characterService;

    @GetMapping
    public Result<List<GameCharacter>> list(@RequestParam(required = false) String keyword) {
        return Result.ok(characterService.search(keyword));
    }

    @GetMapping("/{id}")
    public Result<GameCharacter> detail(@PathVariable Long id) {
        return Result.ok(characterService.getById(id));
    }

    @PostMapping
    public Result<Boolean> create(@Valid @RequestBody GameCharacter character) {
        return Result.ok(characterService.save(character));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @Valid @RequestBody GameCharacter character) {
        character.setId(id);
        return Result.ok(characterService.updateById(character));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.ok(characterService.removeById(id));
    }

    /** 角色聚合配置：角色 + 初始属性 + 成长绑定 */
    @GetMapping("/{id}/config")
    public Result<CharacterConfigResponse> config(@PathVariable Long id) {
        return Result.ok(characterService.getConfig(id));
    }

    @PutMapping("/{id}/config")
    public Result<Void> saveConfig(@PathVariable Long id, @Valid @RequestBody CharacterConfigRequest req,
                                   @RequestAttribute(JwtInterceptor.ATTR_USERNAME) String operator) {
        characterService.saveConfig(id, req, operator);
        return Result.ok();
    }

    /** 配置版本列表 */
    @GetMapping("/{id}/versions")
    public Result<List<ConfigVersion>> versions(@PathVariable Long id) {
        return Result.ok(characterService.listVersions(id));
    }

    /** 回滚到指定版本 */
    @PostMapping("/{id}/rollback/{versionId}")
    public Result<Void> rollback(@PathVariable Long id, @PathVariable Long versionId,
                                 @RequestAttribute(JwtInterceptor.ATTR_USERNAME) String operator) {
        characterService.rollback(id, versionId, operator);
        return Result.ok();
    }

    /** 导出 JSON 配置（供游戏端加载） */
    @GetMapping("/{id}/export")
    public Result<Map<String, Object>> export(@PathVariable Long id,
                                              @RequestParam(defaultValue = "100") int maxLevel) {
        return Result.ok(characterService.export(id, maxLevel));
    }

    /** 批量导出全部角色配置 */
    @GetMapping("/export-all")
    public Result<List<Map<String, Object>>> exportAll(@RequestParam(defaultValue = "100") int maxLevel) {
        List<Map<String, Object>> all = characterService.list().stream()
                .map(GameCharacter::getId)
                .map(id -> characterService.export(id, maxLevel))
                .toList();
        return Result.ok(all);
    }
}
