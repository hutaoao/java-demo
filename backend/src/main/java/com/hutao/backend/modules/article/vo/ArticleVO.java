package com.hutao.backend.modules.article.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章出参。
 *
 * <p>只暴露需要给前端的字段，不直接把实体返回，避免内部字段泄露、也避免表结构变化直接影响接口契约。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter 等，Jackson 序列化需要 getter
public class ArticleVO {

    /** 主键 */
    private Long id;

    /** 标题 */
    private String title;

    /** 正文 */
    private String content;

    /** 状态：0 草稿，1 已发布 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 版本号，修改时需带回，用于乐观锁 */
    private Integer version;

    /** 作者 id */
    private Long authorId;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
