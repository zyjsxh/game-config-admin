package com.gameconfig.module.game.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gameconfig.common.BusinessException;
import com.gameconfig.module.game.dto.BaseAttrItem;
import com.gameconfig.module.game.dto.CharacterConfigRequest;
import com.gameconfig.module.game.dto.CharacterConfigResponse;
import com.gameconfig.module.game.dto.GrowthBindItem;
import com.gameconfig.module.game.entity.CharacterBaseAttribute;
import com.gameconfig.module.game.entity.CharacterGrowth;
import com.gameconfig.module.game.entity.ConfigVersion;
import com.gameconfig.module.game.entity.FormulaDef;
import com.gameconfig.module.game.entity.GameCharacter;
import com.gameconfig.module.game.entity.GrowthCurve;
import com.gameconfig.module.game.mapper.CharacterBaseAttributeMapper;
import com.gameconfig.module.game.mapper.CharacterGrowthMapper;
import com.gameconfig.module.game.mapper.ConfigVersionMapper;
import com.gameconfig.module.game.mapper.FormulaDefMapper;
import com.gameconfig.module.game.mapper.GameCharacterMapper;
import com.gameconfig.module.game.mapper.GrowthCurveMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 游戏角色服务（含聚合配置读写、版本管理、导出） */
@Service
@RequiredArgsConstructor
public class CharacterService extends ServiceImpl<GameCharacterMapper, GameCharacter> {

    private final CharacterBaseAttributeMapper baseAttrMapper;
    private final CharacterGrowthMapper growthMapper;
    private final GrowthCurveMapper curveMapper;
    private final ConfigVersionMapper versionMapper;
    private final FormulaDefMapper formulaMapper;
    private final CalcService calcService;
    private final ObjectMapper objectMapper;

    /** 角色配置详情：角色 + 初始属性 + 成长绑定 */
    public CharacterConfigResponse getConfig(Long id) {
        GameCharacter character = getById(id);
        if (character == null) {
            throw new BusinessException("角色不存在: id=" + id);
        }
        CharacterConfigResponse resp = new CharacterConfigResponse();
        resp.setCharacter(character);
        resp.setBaseAttributes(baseAttrMapper.selectList(new LambdaQueryWrapper<CharacterBaseAttribute>()
                        .eq(CharacterBaseAttribute::getCharacterId, id)).stream()
                .map(b -> {
                    BaseAttrItem item = new BaseAttrItem();
                    item.setAttributeCode(b.getAttributeCode());
                    item.setBaseValue(b.getBaseValue());
                    return item;
                }).toList());
        resp.setGrowthBindings(growthMapper.selectList(new LambdaQueryWrapper<CharacterGrowth>()
                        .eq(CharacterGrowth::getCharacterId, id)).stream()
                .map(g -> {
                    GrowthBindItem item = new GrowthBindItem();
                    item.setAttributeCode(g.getAttributeCode());
                    item.setCurveId(g.getCurveId());
                    return item;
                }).toList());
        return resp;
    }

    /** 保存聚合配置并记录版本 */
    @Transactional
    public void saveConfig(Long id, CharacterConfigRequest req, String operator) {
        applyConfig(id, req);
        recordVersion(id, operator, "保存配置", req);
    }

    /** 校验并应用配置：先校验，再全删全插（配置量小，简单可靠） */
    private void applyConfig(Long id, CharacterConfigRequest req) {
        GameCharacter character = getById(id);
        if (character == null) {
            throw new BusinessException("角色不存在: id=" + id);
        }
        // 校验初始属性
        for (BaseAttrItem item : req.getBaseAttributes()) {
            if (item.getAttributeCode() == null || item.getBaseValue() == null) {
                throw new BusinessException("初始属性项不完整: " + item.getAttributeCode());
            }
        }
        // 校验成长绑定：属性必须存在于初始属性，曲线必须存在
        for (GrowthBindItem item : req.getGrowthBindings()) {
            boolean hasBase = req.getBaseAttributes().stream()
                    .anyMatch(b -> b.getAttributeCode().equals(item.getAttributeCode()));
            if (!hasBase) {
                throw new BusinessException("属性 %s 没有初始值，无法绑定成长曲线".formatted(item.getAttributeCode()));
            }
            GrowthCurve curve = curveMapper.selectById(item.getCurveId());
            if (curve == null) {
                throw new BusinessException("成长曲线不存在: id=" + item.getCurveId());
            }
        }
        // 全删全插
        baseAttrMapper.delete(new LambdaQueryWrapper<CharacterBaseAttribute>()
                .eq(CharacterBaseAttribute::getCharacterId, id));
        growthMapper.delete(new LambdaQueryWrapper<CharacterGrowth>()
                .eq(CharacterGrowth::getCharacterId, id));
        for (BaseAttrItem item : req.getBaseAttributes()) {
            CharacterBaseAttribute b = new CharacterBaseAttribute();
            b.setCharacterId(id);
            b.setAttributeCode(item.getAttributeCode());
            b.setBaseValue(item.getBaseValue());
            baseAttrMapper.insert(b);
        }
        for (GrowthBindItem item : req.getGrowthBindings()) {
            CharacterGrowth g = new CharacterGrowth();
            g.setCharacterId(id);
            g.setAttributeCode(item.getAttributeCode());
            g.setCurveId(item.getCurveId());
            growthMapper.insert(g);
        }
    }

    // ==================== 版本管理 ====================

    /** 记录一次配置快照 */
    private void recordVersion(Long id, String operator, String remark, CharacterConfigRequest req) {
        try {
            ConfigVersion latest = versionMapper.selectList(new LambdaQueryWrapper<ConfigVersion>()
                            .eq(ConfigVersion::getCharacterId, id)
                            .orderByDesc(ConfigVersion::getVersionNo)
                            .last("limit 1"))
                    .stream().findFirst().orElse(null);
            ConfigVersion v = new ConfigVersion();
            v.setCharacterId(id);
            v.setVersionNo(latest == null ? 1 : latest.getVersionNo() + 1);
            v.setSnapshot(objectMapper.writeValueAsString(req));
            v.setOperator(operator);
            v.setRemark(remark);
            versionMapper.insert(v);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("版本记录失败: " + e.getMessage());
        }
    }

    /** 版本列表（新->旧） */
    public List<ConfigVersion> listVersions(Long id) {
        return versionMapper.selectList(new LambdaQueryWrapper<ConfigVersion>()
                .eq(ConfigVersion::getCharacterId, id)
                .orderByDesc(ConfigVersion::getVersionNo));
    }

    /** 回滚到指定版本：应用快照并生成一条回滚版本记录 */
    @Transactional
    public void rollback(Long id, Long versionId, String operator) {
        ConfigVersion v = versionMapper.selectById(versionId);
        if (v == null || !v.getCharacterId().equals(id)) {
            throw new BusinessException("版本不存在");
        }
        CharacterConfigRequest req;
        try {
            req = objectMapper.readValue(v.getSnapshot(), CharacterConfigRequest.class);
        } catch (Exception e) {
            throw new BusinessException("版本快照解析失败: " + e.getMessage());
        }
        applyConfig(id, req);
        recordVersion(id, operator, "回滚至 v" + v.getVersionNo(), req);
    }

    // ==================== 导出 JSON ====================

    /**
     * 导出角色完整配置：元信息 + 初始属性 + 曲线定义（含公式表达式解析）+ 预计算数值表。
     * 游戏端拿到后可直接加载，也可以只用曲线定义自行计算。
     */
    public Map<String, Object> export(Long id, int maxLevel) {
        GameCharacter character = getById(id);
        if (character == null) {
            throw new BusinessException("角色不存在: id=" + id);
        }
        List<CharacterBaseAttribute> bases = baseAttrMapper.selectList(
                new LambdaQueryWrapper<CharacterBaseAttribute>()
                        .eq(CharacterBaseAttribute::getCharacterId, id));
        List<CharacterGrowth> growths = growthMapper.selectList(
                new LambdaQueryWrapper<CharacterGrowth>()
                        .eq(CharacterGrowth::getCharacterId, id));

        List<Map<String, Object>> curveDefs = new ArrayList<>();
        for (CharacterGrowth g : growths) {
            GrowthCurve c = curveMapper.selectById(g.getCurveId());
            if (c == null) continue;
            Map<String, Object> def = new HashMap<>();
            def.put("attributeCode", g.getAttributeCode());
            def.put("curveId", c.getId());
            def.put("curveName", c.getName());
            def.put("type", c.getType());
            def.put("params", c.getParams());
            def.put("formulaCode", c.getFormulaCode());
            if (c.getFormulaCode() != null && !c.getFormulaCode().isBlank()) {
                FormulaDef f = formulaMapper.selectOne(new LambdaQueryWrapper<FormulaDef>()
                        .eq(FormulaDef::getCode, c.getFormulaCode()));
                if (f != null) def.put("formulaExpression", f.getExpression());
            }
            curveDefs.add(def);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("character", character);
        result.put("baseAttributes", bases);
        result.put("curves", curveDefs);
        result.put("levels", Map.of("min", 1, "max", maxLevel));
        result.put("precomputed", calcService.preview(id, 1, maxLevel));
        result.put("exportedAt", java.time.LocalDateTime.now().toString());
        return result;
    }

    /** 删除角色时级联清理配置 */
    @Transactional
    @Override
    public boolean removeById(java.io.Serializable id) {
        baseAttrMapper.delete(new LambdaQueryWrapper<CharacterBaseAttribute>()
                .eq(CharacterBaseAttribute::getCharacterId, (Long) id));
        growthMapper.delete(new LambdaQueryWrapper<CharacterGrowth>()
                .eq(CharacterGrowth::getCharacterId, (Long) id));
        return super.removeById(id);
    }

    /** 关键字分页查询 */
    public List<GameCharacter> search(String keyword) {
        LambdaQueryWrapper<GameCharacter> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.like(GameCharacter::getName, keyword).or().like(GameCharacter::getCode, keyword);
        }
        return list(qw.orderByDesc(GameCharacter::getId));
    }
}
