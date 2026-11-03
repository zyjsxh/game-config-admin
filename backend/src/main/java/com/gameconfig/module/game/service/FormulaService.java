package com.gameconfig.module.game.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gameconfig.common.BusinessException;
import com.gameconfig.module.game.entity.FormulaDef;
import com.gameconfig.module.game.mapper.FormulaDefMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

/** 公式服务 */
@Service
@RequiredArgsConstructor
public class FormulaService extends ServiceImpl<FormulaDefMapper, FormulaDef> {

    private final CalcService calcService;

    @Override
    public boolean save(FormulaDef def) {
        check(def);
        return super.save(def);
    }

    @Override
    public boolean updateById(FormulaDef def) {
        check(def);
        return super.updateById(def);
    }

    private void check(FormulaDef def) {
        if (def.getExpression() == null || def.getExpression().isBlank()) {
            throw new BusinessException("公式表达式不能为空");
        }
        calcService.validateExpression(def.getExpression());
    }

    /** 公式试算：expression + 变量表 */
    public Object test(String expression, Map<String, Object> variables) {
        calcService.validateExpression(expression);
        return calcService.execFormula(expression, variables == null ? Map.of() : variables);
    }
}
