package com.hutao.backend.common.context;

/**
 * 当前请求的登录用户上下文。
 *
 * <p>基于 {@link ThreadLocal}：一次请求对应一个线程，拦截器在请求开始时 set，
 * 请求结束后 clear。业务代码通过它获取当前用户，不用层层传参。
 *
 * <p>注意：必须在拦截器的 {@code afterCompletion} 里清理，否则线程池复用会串号。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    /**
     * 放入当前登录用户。
     *
     * @param user 登录用户
     */
    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    /**
     * 获取当前登录用户，未登录时为 null。
     *
     * @return 登录用户或 null
     */
    public static LoginUser get() {
        return HOLDER.get();
    }

    /**
     * 获取当前用户 id，未登录时为 null。
     *
     * @return 用户 id 或 null
     */
    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.id();
    }

    /**
     * 获取当前用户名，未登录时为 null。
     *
     * @return 用户名或 null
     */
    public static String getUsername() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.username();
    }

    /**
     * 获取当前用户角色，未登录时为 null。
     *
     * @return 角色或 null
     */
    public static String getRole() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.role();
    }

    /**
     * 清理上下文，防止线程复用导致串号。
     */
    public static void clear() {
        HOLDER.remove();
    }
}
