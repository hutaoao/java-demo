package com.hutao.backend.modules.article.dto;

import com.hutao.backend.common.model.PageQuery;
import lombok.Getter;
import lombok.Setter;

/**
 * 文章分页查询入参。
 *
 * <p>继承 {@link PageQuery} 复用 pageNum/pageSize 和校验，再补充业务筛选条件；
 * 条件为空时不参与查询。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：生成 getter
@Setter  // Lombok：生成 setter，查询参数绑定需要
public class ArticleQueryDTO extends PageQuery {

    /** 标题，模糊查询，可空 */
    private String title;

    /** 状态，精确查询，可空 */
    private Integer status;
}
