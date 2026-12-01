package com.hutao.backend.framework.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.hutao.backend.common.context.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器。
 *
 * <p>插入时填创建人/创建时间/更新时间，更新时填更新人/更新时间，
 * 对应 {@code BaseEntity} 上 {@code @TableField(fill = ...)} 的字段。
 *
 * <p>createBy/updateBy 取当前登录用户（第 7 步接入）；未登录场景（如注册）用 system 占位。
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
        this.strictInsertFill(metaObject, "createBy", String.class, currentOperator());
        this.strictInsertFill(metaObject, "updateBy", String.class, currentOperator());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // strictUpdateFill：更新时填充，覆盖旧值
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "updateBy", String.class, currentOperator());
    }

    /**
     * 当前操作人：已登录取用户名，未登录用 system。
     *
     * @return 操作人
     */
    private String currentOperator() {
        String username = UserContext.getUsername();
        return username == null ? "system" : username;
    }
}
