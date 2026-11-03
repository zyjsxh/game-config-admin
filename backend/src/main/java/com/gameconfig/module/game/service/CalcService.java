package com.gameconfig.module.game.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gameconfig.common.BusinessException;
import com.gameconfig.module.game.entity.CharacterBaseAttribute;
import com.gameconfig.module.game.entity.CharacterGrowth;
import com.gameconfig.module.game.entity.FormulaDef;
import com.gameconfig.module.game.entity.GrowthCurve;
import com.gameconfig.module.game.mapper.CharacterBaseAttributeMapper;
import com.gameconfig.module.game.mapper.CharacterGrowthMapper;
import com.gameconfig.module.game.mapper.FormulaDefMapper;
import com.gameconfig.module.game.mapper.GrowthCurveMapper;
import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.Expression;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数值计算引擎
 * 核心方法 evalCurve(curve, base, level)：把「成长曲线 + 1级白值 + 等级」算成该等级的属性值。
 */
@Service
@RequiredArgsConstructor
public class CalcService {

    private final GrowthCurveMapper curveMapper;
    private final FormulaDefMapper formulaMapper;
    private final CharacterBaseAttributeMapper baseAttrMapper;
    private final CharacterGrowthMapper growthMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 把曲线 params JSON 字符串解析成 Map */
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseParams(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            throw new BusinessException("params JSON 格式错误: " + e.getMessage());
        }
    }

    /** 曲线类型常量 */
    public static final String LINEAR = "LINEAR";
    public static final String EXP = "EXP";
    public static final String POLY = "POLY";
    public static final String PIECEWISE = "PIECEWISE";
    public static final String FORMULA = "FORMULA";

    /**
     * 计算某角色某属性在 level 级的数值
     */
    public double evalCurve(GrowthCurve curve, double base, int level) {
        try {
            // PIECEWISE 的 params 是数组，其余是对象
            Map<String, Object> params = PIECEWISE.equals(curve.getType())
                    ? Map.of() : parseParams(curve.getParams());
            return switch (curve.getType()) {
                case LINEAR -> base + num(params.get("a")) * (level - 1);
                case EXP -> base * Math.pow(num(params.get("a")), level - 1);
                case POLY -> base * Math.pow(level, num(params.get("a")));
                case PIECEWISE -> evalPiecewise(curve.getParams(), base, level);
                case FORMULA -> evalFormulaCurve(curve, params, base, level);
                default -> throw new BusinessException("未知曲线类型: " + curve.getType());
            };
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("曲线[%s]计算失败(lv=%d): %s".formatted(curve.getName(), level, e.getMessage()));
        }
    }

    /** 分段曲线：params=[{"maxLv":10,"a":5},{"maxLv":20,"a":3},...]，每段线性增量，最后一段之后沿用最后段 */
    private double evalPiecewise(String paramsJson, double base, int level) {
        try {
            JsonNode segs = objectMapper.readTree(paramsJson);
            if (!segs.isArray() || segs.isEmpty()) {
                throw new BusinessException("分段曲线 params 应为 [{\"maxLv\":..,\"a\":..},..] 数组");
            }
            double carry = base; // 上一段结束时的累计值
            int prevMax = 1;
            for (JsonNode seg : segs) {
                int maxLv = seg.path("maxLv").asInt(Integer.MAX_VALUE);
                double a = seg.path("a").asDouble();
                if (level <= maxLv) {
                    return round2(carry + a * (level - prevMax));
                }
                carry = carry + a * (maxLv - prevMax);
                prevMax = maxLv;
            }
            // level 超过所有段：沿用最后一段的增量
            JsonNode last = segs.get(segs.size() - 1);
            double a = last.path("a").asDouble();
            return round2(carry + a * (level - prevMax));
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("分段曲线参数解析失败: " + e.getMessage());
        }
    }

    /** 公式曲线：表达式可用 lv、base 及曲线 params 里的所有键作为变量 */
    private double evalFormulaCurve(GrowthCurve curve, Map<String, Object> params, double base, int level) {
        FormulaDef formula = formulaMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FormulaDef>()
                        .eq(FormulaDef::getCode, curve.getFormulaCode()));
        if (formula == null || formula.getEnabled() != 1) {
            throw new BusinessException("公式不存在或未启用: " + curve.getFormulaCode());
        }
        Map<String, Object> env = new HashMap<>(params);
        env.put("lv", (double) level);
        env.put("base", base);
        return execFormula(formula.getExpression(), env);
    }

    /** 执行一条 Aviator 表达式 */
    public double execFormula(String expression, Map<String, Object> env) {
        try {
            Expression compiled = AviatorEvaluator.compile(expression, true);
            Object result = compiled.execute(env);
            return ((Number) result).doubleValue();
        } catch (Exception e) {
            throw new BusinessException("公式执行失败: %s（%s）".formatted(expression, e.getMessage()));
        }
    }

    /** 校验表达式能否编译（公式保存/试算前调用） */
    public void validateExpression(String expression) {
        try {
            AviatorEvaluator.validate(expression);
        } catch (Exception e) {
            throw new BusinessException("表达式语法错误: " + e.getMessage());
        }
    }

    /** 角色全等级预览：返回 [{level:1, hp:1000, atk:80, ...}, ...] */
    public List<Map<String, Object>> preview(Long characterId, int minLevel, int maxLevel) {
        if (maxLevel < minLevel) {
            throw new BusinessException("maxLevel 不能小于 minLevel");
        }
        if (maxLevel - minLevel > 2000) {
            throw new BusinessException("等级跨度过大（最多2000级）");
        }
        List<CharacterBaseAttribute> bases = baseAttrMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CharacterBaseAttribute>()
                        .eq(CharacterBaseAttribute::getCharacterId, characterId));
        List<CharacterGrowth> growths = growthMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CharacterGrowth>()
                        .eq(CharacterGrowth::getCharacterId, characterId));
        Map<String, Double> baseMap = new HashMap<>();
        bases.forEach(b -> baseMap.put(b.getAttributeCode(), b.getBaseValue().doubleValue()));
        Map<String, GrowthCurve> curveMap = new HashMap<>();
        growths.forEach(g -> {
            GrowthCurve c = curveMapper.selectById(g.getCurveId());
            if (c != null) curveMap.put(g.getAttributeCode(), c);
        });

        java.util.List<Map<String, Object>> rows = new java.util.ArrayList<>();
        for (int lv = minLevel; lv <= maxLevel; lv++) {
            final int level = lv;
            Map<String, Object> row = new HashMap<>();
            row.put("level", level);
            baseMap.forEach((attrCode, base) -> {
                GrowthCurve curve = curveMap.get(attrCode);
                double v = curve == null ? base : evalCurve(curve, base, level);
                row.put(attrCode, round2(v));
            });
            rows.add(row);
        }
        return rows;
    }

    /** 单条曲线采样（曲线编辑页预览用） */
    public Map<String, Object> sample(GrowthCurve curve, double base, int minLevel, int maxLevel) {
        Map<String, Object> res = new HashMap<>();
        List<Integer> levels = new java.util.ArrayList<>();
        List<Double> values = new java.util.ArrayList<>();
        for (int lv = Math.max(1, minLevel); lv <= maxLevel; lv++) {
            levels.add(lv);
            values.add(round2(evalCurve(curve, base, lv)));
        }
        res.put("levels", levels);
        res.put("values", values);
        return res;
    }

    private static double num(Object o) {
        if (o == null) throw new BusinessException("曲线缺少必要参数 a");
        return ((Number) o).doubleValue();
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
