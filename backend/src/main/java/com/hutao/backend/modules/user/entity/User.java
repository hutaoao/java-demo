package com.hutao.backend.modules.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hutao.backend.common.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户实体，对应表 {@code sys_user}。
 *
 * <p>password 存的是 BCrypt 哈希，不是明文；对外返回时用 {@code UserVO}，绝不带出密码。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：生成 getter
@Setter  // Lombok：生成 setter
@TableName("sys_user")  // MyBatis-Plus：声明对应表名
public class User extends BaseEntity {

    @TableId(type = IdType.AUTO)  // MyBatis-Plus：主键由数据库自增
    private Long id;

    /** 用户名，唯一 */
    private String username;

    /** BCrypt 密码哈希 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 角色：ADMIN / EDITOR */
    private String role;

    /** 状态：1 启用，0 禁用 */
    private Integer status;
}
