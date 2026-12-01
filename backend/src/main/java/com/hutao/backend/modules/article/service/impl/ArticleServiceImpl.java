package com.hutao.backend.modules.article.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hutao.backend.common.context.UserContext;
import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import com.hutao.backend.common.model.PageVO;
import com.hutao.backend.modules.article.dto.ArticleDTO;
import com.hutao.backend.modules.article.dto.ArticleQueryDTO;
import com.hutao.backend.modules.article.entity.Article;
import com.hutao.backend.modules.article.mapper.ArticleMapper;
import com.hutao.backend.modules.article.service.ArticleService;
import com.hutao.backend.modules.article.vo.ArticleVO;
import com.hutao.backend.modules.audit.model.AuditResult;
import com.hutao.backend.modules.audit.service.ArticleAuditService;
import com.hutao.backend.modules.operationlog.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 文章业务实现。
 *
 * <p>依赖通过构造器注入（{@link RequiredArgsConstructor} 自动生成构造器），
 * 而不是字段 {@code @Autowired}：依赖不可变、单测可直接 new、循环依赖启动即暴露。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Service  // Spring：把该类注册为业务层 Bean
@RequiredArgsConstructor  // Lombok：为 final 字段生成构造器，Spring 用它完成依赖注入
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final OperationLogService operationLogService;
    private final ArticleAuditService articleAuditService;

    @Override
    public Long create(ArticleDTO dto) {
        checkAudit(dto);
        Article article = new Article();
        BeanUtils.copyProperties(dto, article);  // Spring：把 DTO 同名属性拷贝到实体（DTO → Entity）
        article.setAuthorId(UserContext.getUserId());  // 作者 = 当前登录用户
        articleMapper.insert(article);  // MyBatis-Plus：单表插入，insert 后实体 id 会被回填
        return article.getId();
    }

    @Override
    public void update(Long id, ArticleDTO dto) {
        if (dto.getVersion() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "version 不能为空");
        }
        Article existing = requireArticle(id);  // 先确认存在，才能区分"数据不存在"和"版本冲突"
        checkWritePermission(existing);
        checkAudit(dto);
        Article article = new Article();
        BeanUtils.copyProperties(dto, article);  // Spring：把 DTO 字段拷到实体
        article.setId(id);  // id 从 URL 路径来，不使用 DTO 里的 id
        int rows = articleMapper.updateById(article);  // 带 version 条件更新，并自动把 version + 1
        if (rows == 0) {
            throw new BusinessException(ErrorCode.CONCURRENT_UPDATE);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)  // Spring：声明式事务，任何异常都回滚
    public void publish(Long id) {
        Article article = requireArticle(id);
        checkWritePermission(article);
        if (Integer.valueOf(1).equals(article.getStatus())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "文章已发布");
        }
        Article update = new Article();
        update.setId(id);
        update.setStatus(1);
        update.setVersion(article.getVersion());  // 带上当前版本，参与乐观锁
        int rows = articleMapper.updateById(update);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.CONCURRENT_UPDATE);
        }
        // 与上面的更新处于同一事务：这里失败，上面的状态更新也会回滚
        operationLogService.record("article", "publish", id, "发布文章：" + article.getTitle());
    }

    @Override
    public void delete(Long id) {
        Article article = requireArticle(id);
        checkWritePermission(article);
        articleMapper.deleteById(id);  // MyBatis-Plus：按主键逻辑删除
    }

    @Override
    public ArticleVO getById(Long id) {
        return toVO(requireArticle(id));
    }

    @Override
    public PageVO<ArticleVO> page(ArticleQueryDTO query) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        // 条件构造器：第一个参数为 true 时才拼接该条件，省去手动 if 判空
        wrapper.like(StringUtils.hasText(query.getTitle()), Article::getTitle, query.getTitle())
                .eq(query.getStatus() != null, Article::getStatus, query.getStatus())
                .orderByDesc(Article::getCreateTime);
        Page<Article> page = new Page<>(query.getPageNum(), query.getPageSize());
        Page<Article> result = articleMapper.selectPage(page, wrapper);  // 自动拼 LIMIT 并查询总数
        List<ArticleVO> records = result.getRecords().stream()
                .map(this::toVO)
                .toList();
        return PageVO.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 内容审核：不通过时抛 3004。
     *
     * @param dto 文章入参
     */
    private void checkAudit(ArticleDTO dto) {
        AuditResult result = articleAuditService.audit(dto);
        if (!result.passed()) {
            throw new BusinessException(ErrorCode.AUDIT_REJECTED, result.reason());
        }
    }

    /**
     * 校验当前用户是否有权修改该文章：ADMIN 任意，EDITOR 只能改自己的。
     *
     * @param article 文章实体
     */
    private void checkWritePermission(Article article) {
        if ("ADMIN".equals(UserContext.getRole())) {
            return;
        }
        Long userId = UserContext.getUserId();
        if (userId == null || !userId.equals(article.getAuthorId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    /**
     * 查询文章，不存在则抛业务异常。
     *
     * @param id 文章 id
     * @return 文章实体
     */
    private Article requireArticle(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        return article;
    }

    /**
     * Entity → VO。
     *
     * @param article 文章实体
     * @return 文章出参
     */
    private ArticleVO toVO(Article article) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);  // Spring：把实体同名属性拷贝到 VO（Entity → VO）
        return vo;
    }
}
