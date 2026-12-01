package com.hutao.backend.modules.user.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录结果。
 *
 * <p>前端拿到后，把 token 存起来，后续请求带 {@code Authorization: Bearer <token>}。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter
@AllArgsConstructor  // Lombok：生成全参构造器，方便一次性组装
public class LoginVO {

    /** JWT 字符串 */
    private String token;

    /** token 类型，固定 Bearer */
    private String tokenType;

    /** 有效期（秒） */
    private long expireSeconds;

    /** 当前用户信息 */
    private UserVO user;
}
