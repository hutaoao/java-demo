package com.hutao.backend.framework.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器。
 *
 * <p>插入时填创建人/创建时间/更新时间，更新时填更新人/更新时间，
 * 对应 {@code BaseEntity} 上 {@code @TableField(fill = ...)} 的字段。
 *
 * <p>第 7 步接入登录后，createBy/updateBy 会改为当前登录用户；本步先用 system 占位。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Component  // Spring：注册为 Bean，MyBatis-Plus 会自动发现并使用它
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        // strictInsertFill：仅当字段为空时才填充，不会覆盖调用方已设置的值
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "createBy", String.class, "system");
        this.strictInsertFill(metaObject, "updateBy", String.class, "system");
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // strictUpdateFill：更新时填充，覆盖旧值
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "updateBy", String.class, "system");
    }
}
