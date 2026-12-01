package com.hutao.backend.modules.audit.service.impl;

import com.hutao.backend.modules.article.dto.ArticleDTO;
import com.hutao.backend.modules.audit.model.AuditResult;
import com.hutao.backend.modules.audit.service.ArticleAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 关键词审核：标题或正文命中敏感词就拒绝。
 *
 * <p>词库来自 {@code app.audit.keywords}，逗号分隔。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Service  // Spring：注册为 Bean
@ConditionalOnProperty(name = "app.audit.mode", havingValue = "keyword")  // Spring Boot：仅 mode=keyword 时启用
public class KeywordAuditServiceImpl implements ArticleAuditService {

    private static final Logger log = LoggerFactory.getLogger(KeywordAuditServiceImpl.class);

    private final List<String> keywords;

    public KeywordAuditServiceImpl(@Value("${app.audit.keywords:}") String keywords) {  // Spring：读取逗号分隔的词库
        this.keywords = Arrays.stream(keywords.split(","))
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                .toList();
        log.info("内容审核：关键词模式已启用，词库={}", this.keywords);
    }

    @Override
    public AuditResult audit(ArticleDTO dto) {
        for (String keyword : keywords) {
            if (dto.getTitle() != null && dto.getTitle().contains(keyword)) {
                return AuditResult.reject("标题包含敏感词：" + keyword);
            }
            if (dto.getContent() != null && dto.getContent().contains(keyword)) {
                return AuditResult.reject("正文包含敏感词：" + keyword);
            }
        }
        return AuditResult.pass();
    }
}
