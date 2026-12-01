package com.hutao.backend.modules.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户出参。
 *
 * <p>刻意不包含 password，避免密码哈希泄露给前端。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter，Jackson 序列化需要 getter
public class UserVO {

    /** 主键 */
    private Long id;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 角色：ADMIN / EDITOR */
    private String role;

    /** 状态：1 启用，0 禁用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
