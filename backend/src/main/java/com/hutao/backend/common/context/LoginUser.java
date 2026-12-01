package com.hutao.backend.common.context;

/**
 * 当前登录用户（从 token 解析出来，放在 ThreadLocal 里）。
 *
 * <p>使用 record：不可变、字段少，适合做只读的上下文载体。
 *
 * @param id       用户 id
 * @param username 用户名
 * @param role     角色：ADMIN / EDITOR
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public record LoginUser(Long id, String username, String role) {
}
