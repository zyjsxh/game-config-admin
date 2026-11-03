package com.gameconfig.module.game.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gameconfig.common.BusinessException;
import com.gameconfig.module.game.entity.AttributeDef;
import com.gameconfig.module.game.mapper.AttributeDefMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/** 属性字典服务 */
@Service
public class AttributeService extends ServiceImpl<AttributeDefMapper, AttributeDef> {

    @Override
    public boolean save(AttributeDef def) {
        checkCodeUnique(def);
        return super.save(def);
    }

    @Override
    public boolean updateById(AttributeDef def) {
        checkCodeUnique(def);
        return super.updateById(def);
    }

    private void checkCodeUnique(AttributeDef def) {
        Long count = lambdaQuery().eq(AttributeDef::getCode, def.getCode())
                .ne(def.getId() != null, AttributeDef::getId, def.getId())
                .count();
        if (count > 0) {
            throw new BusinessException("属性编码已存在: " + def.getCode());
        }
    }

    /** 全量列表（按 sort 排序，属性字典量小不分页） */
    public List<AttributeDef> listAll() {
        return list(new LambdaQueryWrapper<AttributeDef>().orderByAsc(AttributeDef::getSort));
    }
}
