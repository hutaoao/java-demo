package com.hutao.backend.common.model;

import lombok.Data;

import java.util.List;

/**
 * 分页出参。
 *
 * <p>不直接返回 MyBatis-Plus 的 {@code Page}，避免把持久层类型暴露给前端；
 * 只保留前端需要的分页信息。
 *
 * @param <T> 记录类型
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter，Jackson 序列化需要 getter
public class PageVO<T> {

    /** 当前页数据 */
    private List<T> records;

    /** 总记录数 */
    private long total;

    /** 当前页码 */
    private long pageNum;

    /** 每页条数 */
    private long pageSize;

    /** 总页数 */
    private long pages;

    /**
     * 构造分页出参。
     *
     * @param records  当前页数据
     * @param total    总记录数
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param <T>      记录类型
     * @return 分页出参
     */
    public static <T> PageVO<T> of(List<T> records, long total, long pageNum, long pageSize) {
        PageVO<T> vo = new PageVO<>();
        vo.setRecords(records);
        vo.setTotal(total);
        vo.setPageNum(pageNum);
        vo.setPageSize(pageSize);
        vo.setPages(pageSize == 0 ? 0 : (total + pageSize - 1) / pageSize);
        return vo;
    }
}
