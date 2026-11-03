package com.gameconfig.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/** 分页返回结构 */
@Data
public class PageResult<T> {
    private long total;
    private long pages;
    private long current;
    private List<T> records;

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> r = new PageResult<>();
        r.total = page.getTotal();
        r.pages = page.getPages();
        r.current = page.getCurrent();
        r.records = page.getRecords();
        return r;
    }
}
