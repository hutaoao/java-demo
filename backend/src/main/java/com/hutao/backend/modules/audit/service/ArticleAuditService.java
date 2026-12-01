package com.hutao.backend.modules.audit.service;

import com.hutao.backend.modules.article.dto.ArticleDTO;
import com.hutao.backend.modules.audit.model.AuditResult;

/**
 * 文章内容审核策略。
 *
 * <p>一个接口、多个实现：
 * <ul>
 *   <li>{@code PassThroughAuditServiceImpl}：直通，默认；</li>
 *   <li>{@code KeywordAuditServiceImpl}：关键词审核。</li>
 * </ul>
 *
 * 具体启用哪个由 {@code app.audit.mode} 决定，见各实现上的 {@code @ConditionalOnProperty}。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public interface ArticleAuditService {

    /**
     * 审核文章内容。
     *
     * @param dto 文章入参
     * @return 审核结果
     */
    AuditResult audit(ArticleDTO dto);
}
