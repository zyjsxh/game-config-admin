package com.gameconfig.module.game.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gameconfig.common.BusinessException;
import com.gameconfig.module.game.entity.GrowthCurve;
import com.gameconfig.module.game.mapper.GrowthCurveMapper;
import com.gameconfig.module.game.service.CalcService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

/** 成长曲线服务 */
@Service
@RequiredArgsConstructor
public class CurveService extends ServiceImpl<GrowthCurveMapper, GrowthCurve> {

    private final CalcService calcService;

    private static final Set<String> TYPES = Set.of(
            CalcService.LINEAR, CalcService.EXP, CalcService.POLY,
            CalcService.PIECEWISE, CalcService.FORMULA);

    @Override
    public boolean save(GrowthCurve curve) {
        check(curve);
        return super.save(curve);
    }

    @Override
    public boolean updateById(GrowthCurve curve) {
        check(curve);
        return super.updateById(curve);
    }

    private void check(GrowthCurve curve) {
        if (curve.getType() == null || !TYPES.contains(curve.getType())) {
            throw new BusinessException("非法曲线类型: " + curve.getType()
                    + "，可选 LINEAR/EXP/POLY/PIECEWISE/FORMULA");
        }
        if (CalcService.FORMULA.equals(curve.getType())
                && (curve.getFormulaCode() == null || curve.getFormulaCode().isBlank())) {
            throw new BusinessException("FORMULA 类型曲线必须绑定 formulaCode");
        }
    }

    /** 曲线采样：以 base=100 为示例白值，供前端预览曲线形状 */
    public Map<String, Object> sample(Long id, double base, int minLevel, int maxLevel) {
        GrowthCurve curve = getById(id);
        if (curve == null) {
            throw new BusinessException("曲线不存在: id=" + id);
        }
        return calcService.sample(curve, base, minLevel, maxLevel);
    }
}
