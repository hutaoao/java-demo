package com.hutao.backend.modules.article.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 文章新增/修改的入参。
 *
 * <p>只包含请求需要传的字段，和数据库实体解耦；字段上的约束由 {@code @Valid} 触发。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter/toString/equals/hashCode
public class ArticleDTO {

    /** 标题，必填，最多 100 字 */
    @NotBlank(message = "title 不能为空")  // jakarta.validation：字符串不能为 null、空串、纯空白
    @Size(max = 100, message = "title 不能超过 100 个字符")  // jakarta.validation：字符串长度上限
    private String title;

    /** 正文，可空 */
    private String content;

    /** 状态：0 草稿，1 已发布 */
    @NotNull(message = "status 不能为空")  // jakarta.validation：不能为 null
    @Min(value = 0, message = "status 只能是 0 或 1")  // jakarta.validation：数值不能小于 0
    @Max(value = 1, message = "status 只能是 0 或 1")  // jakarta.validation：数值不能大于 1
    private Integer status;

    /** 备注 */
    private String remark;

    /** 版本号：修改时必传（乐观锁），新增时忽略 */
    private Integer version;
}
