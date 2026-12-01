package com.hutao.backend.framework.aspect;

import com.hutao.backend.common.annotation.RequireRole;
import com.hutao.backend.common.context.UserContext;
import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 角色校验切面。
 *
 * <p>在标注了 {@link RequireRole} 的方法执行前，检查 {@link UserContext} 里的角色；
 * 未登录返回 2001，角色不匹配返回 2003。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Aspect  // AspectJ：声明切面
@Component  // Spring：注册为 Bean
public class RoleAspect {

    /**
     * 前置通知：方法执行前校验角色。
     *
     * @param requireRole 方法上的角色注解
     */
    @Before("@annotation(requireRole)")  // Spring AOP：拦截带 @RequireRole 的方法
    public void check(RequireRole requireRole) {
        String role = UserContext.getRole();
        if (role == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        boolean allowed = Arrays.stream(requireRole.value()).anyMatch(role::equals);
        if (!allowed) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }
}
