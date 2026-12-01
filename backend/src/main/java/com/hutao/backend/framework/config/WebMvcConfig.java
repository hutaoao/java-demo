package com.hutao.backend.framework.config;

import com.hutao.backend.framework.interceptor.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：注册 JWT 拦截器。
 *
 * <p>拦截所有 {@code /api/**}，放行登录、注册、探针和教学演示接口。
 * 其余接口都需要带 {@code Authorization: Bearer <token>}。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Configuration  // Spring：声明配置类
@RequiredArgsConstructor  // Lombok：生成构造器，注入拦截器
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)  // 注册 JWT 拦截器
                .addPathPatterns("/api/**")       // 拦截所有 API
                .excludePathPatterns(             // 放行不需要登录的接口
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/ping",
                        "/api/demo/**"            // 教学演示接口暂不鉴权
                );
    }
}
