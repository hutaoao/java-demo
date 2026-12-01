package com.hutao.backend.modules.audit.service.impl;

import com.hutao.backend.modules.article.dto.ArticleDTO;
import com.hutao.backend.modules.audit.model.AuditResult;
import com.hutao.backend.modules.audit.service.ArticleAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * 直通审核：所有内容都通过。
 *
 * <p>默认实现，适合开发和演示；生产环境通常换成关键词/第三方审核。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Service  // Spring：注册为 Bean
@ConditionalOnProperty(name = "app.audit.mode", havingValue = "none", matchIfMissing = true)  // Spring Boot：mode 为 none 或未配置时启用
public class PassThroughAuditServiceImpl implements ArticleAuditService {

    private static final Logger log = LoggerFactory.getLogger(PassThroughAuditServiceImpl.class);

    public PassThroughAuditServiceImpl() {
        log.info("内容审核：直通模式（app.audit.mode=none）已启用");
    }

    @Override
    public AuditResult audit(ArticleDTO dto) {
        return AuditResult.pass();
    }
}
