package com.hutao.backend.common.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 业务实体公共字段。
 *
 * <p>所有业务实体继承它，统一拥有创建人/时间、更新人/时间、备注。
 * 字段上的 {@code fill} 会让 MyBatis-Plus 在插入/更新时自动填充，
 * 具体填充逻辑见 {@code MyMetaObjectHandler}。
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

    /** 创建人，插入时自动填充（第 7 步接入登录后改为当前用户） */
    @TableField(fill = FieldFill.INSERT)  // MyBatis-Plus：插入时自动填充该字段
    private String createBy;

    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)  // MyBatis-Plus：插入时自动填充该字段
    private LocalDateTime createTime;

    /** 更新人，插入和更新时都自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)  // MyBatis-Plus：插入和更新时都自动填充
    private String updateBy;

    /** 更新时间，插入和更新时都自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)  // MyBatis-Plus：插入和更新时都自动填充
    private LocalDateTime updateTime;

    /** 备注 */
    private String remark;
}
