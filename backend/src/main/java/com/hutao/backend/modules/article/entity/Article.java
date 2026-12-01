package com.hutao.backend.modules.article.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.hutao.backend.common.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 文章实体，对应表 {@code article}。
 *
 * <p>实体只负责"表 → 对象"的映射，不直接作为接口入参/出参；
 * 入参用 {@code ArticleDTO}，出参用 {@code ArticleVO}。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：生成 getter
@Setter  // Lombok：生成 setter
@TableName("article")  // MyBatis-Plus：声明该实体对应的数据库表名
public class Article extends BaseEntity {

    @TableId(type = IdType.AUTO)  // MyBatis-Plus：标记主键，AUTO 表示由数据库自增生成
    private Long id;

    /** 标题 */
    private String title;

    /** 正文 */
    private String content;

    /** 状态：0 草稿，1 已发布 */
    private Integer status;

    /** 逻辑删除标记：0 未删除，1 已删除（查询时 MP 自动过滤已删除数据） */
    @TableLogic  // MyBatis-Plus：逻辑删除，delete 实际执行 UPDATE deleted=1
    private Integer deleted;

    /** 乐观锁版本号：更新时校验版本并自增，防止并发覆盖 */
    @Version  // MyBatis-Plus：标记乐观锁字段
    private Integer version;

    /** 作者 id，创建时从当前登录用户写入 */
    private Long authorId;
}
