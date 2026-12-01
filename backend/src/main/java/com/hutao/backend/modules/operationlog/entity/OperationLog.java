package com.hutao.backend.modules.operationlog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hutao.backend.common.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 操作日志实体，对应表 {@code operation_log}。
 *
 * <p>只做追加写入，不修改、不逻辑删除；createBy/createTime 由自动填充写入。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：生成 getter
@Setter  // Lombok：生成 setter
@TableName("operation_log")  // MyBatis-Plus：声明对应的表名
public class OperationLog extends BaseEntity {

    @TableId(type = IdType.AUTO)  // MyBatis-Plus：主键由数据库自增
    private Long id;

    /** 模块，如 article */
    private String module;

    /** 动作，如 publish */
    private String action;

    /** 目标对象 id */
    private Long targetId;

    /** 描述 */
    private String content;
}
