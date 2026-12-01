package com.hutao.backend.framework.interceptor;

import com.hutao.backend.common.context.LoginUser;
import com.hutao.backend.common.context.UserContext;
import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import com.hutao.backend.framework.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 登录拦截器。
 *
 * <p>从 {@code Authorization: Bearer <token>} 解析用户并放进 {@link UserContext}；
 * 请求结束后清理 ThreadLocal，避免线程复用导致串号。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Component  // Spring：注册为 Bean，供 WebMvcConfig 注册
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
public class JwtInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;  // 放行 CORS 预检请求
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        LoginUser user = jwtUtils.parse(header.substring(BEARER_PREFIX.length()));
        UserContext.set(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();  // 必须清理，防止线程池复用把上一个用户带过来
    }
}
