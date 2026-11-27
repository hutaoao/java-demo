package com.hutao.backend.modules.article.service.impl;

import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import com.hutao.backend.modules.article.dto.ArticleDTO;
import com.hutao.backend.modules.article.entity.Article;
import com.hutao.backend.modules.article.mapper.ArticleMapper;
import com.hutao.backend.modules.article.service.ArticleService;
import com.hutao.backend.modules.article.vo.ArticleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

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

    @Override
    public Long create(ArticleDTO dto) {
        Article article = new Article();
        BeanUtils.copyProperties(dto, article);  // Spring：把 DTO 同名属性拷贝到实体（DTO → Entity）
        articleMapper.insert(article);  // MyBatis-Plus：单表插入，insert 后实体 id 会被回填
        return article.getId();
    }

    @Override
    public void update(Long id, ArticleDTO dto) {
        Article article = requireArticle(id);
        BeanUtils.copyProperties(dto, article);  // Spring：覆盖可修改字段，DTO 没有 id，所以 id 保持原值
        articleMapper.updateById(article);  // MyBatis-Plus：按主键更新
    }

    @Override
    public void delete(Long id) {
        requireArticle(id);
        articleMapper.deleteById(id);  // MyBatis-Plus：按主键删除
    }

    @Override
    public ArticleVO getById(Long id) {
        return toVO(requireArticle(id));
    }

    @Override
    public List<ArticleVO> list() {
        return articleMapper.selectList(null).stream()  // MyBatis-Plus：null 表示不带条件，查全部
                .map(this::toVO)
                .toList();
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
