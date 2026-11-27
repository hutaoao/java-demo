package com.hutao.backend.modules.article.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hutao.backend.modules.article.entity.Article;

/**
 * 文章数据访问层。
 *
 * <p>继承 MyBatis-Plus 的 {@link BaseMapper} 后，自动拥有单表增删改查方法，
 * 不需要手写 SQL；复杂查询再补自定义方法或 XML。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public interface ArticleMapper extends BaseMapper<Article> {
}
