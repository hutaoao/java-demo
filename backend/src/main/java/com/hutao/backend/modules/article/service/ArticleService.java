package com.hutao.backend.modules.article.service;

import com.hutao.backend.modules.article.dto.ArticleDTO;
import com.hutao.backend.modules.article.vo.ArticleVO;

import java.util.List;

/**
 * 文章业务接口。
 *
 * <p>接口定义"能做什么"，实现类负责"怎么做"；Controller 只依赖接口，便于替换实现和加事务/AOP 代理。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public interface ArticleService {

    /**
     * 新增文章。
     *
     * @param dto 文章入参
     * @return 新文章 id
     */
    Long create(ArticleDTO dto);

    /**
     * 修改文章。
     *
     * @param id  文章 id
     * @param dto 文章入参
     */
    void update(Long id, ArticleDTO dto);

    /**
     * 删除文章。
     *
     * @param id 文章 id
     */
    void delete(Long id);

    /**
     * 按 id 查询。
     *
     * @param id 文章 id
     * @return 文章出参
     */
    ArticleVO getById(Long id);

    /**
     * 查询全部文章（分页将在第 4 步加入）。
     *
     * @return 文章列表
     */
    List<ArticleVO> list();
}
