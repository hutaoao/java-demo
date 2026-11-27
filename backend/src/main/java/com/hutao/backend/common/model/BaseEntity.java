package com.hutao.backend.common.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 业务实体公共字段。
 *
 * <p>所有业务实体继承它，统一拥有创建人/时间、更新人/时间、备注。
 * 自动填充在第 4 步接入（{@code MetaObjectHandler}），本步先只声明字段。
 *
 * <p>{@code id} 不放在这里：不同表的主键类型可能不同，由各实体自己声明。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：生成所有字段的 getter
@Setter  // Lombok：生成所有字段的 setter
public class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 创建人 */
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 备注 */
    private String remark;
}
