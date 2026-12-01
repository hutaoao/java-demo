package com.hutao.backend.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密配置。
 *
 * <p>只引入 spring-security-crypto 提供 BCrypt，不引入完整的 Spring Security 过滤链。
 * BCrypt 自带随机盐，相同密码每次哈希结果不同，无法反推明文。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Configuration  // Spring：声明配置类
public class PasswordConfig {

    /**
     * BCrypt 密码编码器。
     *
     * @return 密码编码器
     */
    @Bean  // Spring：注册为 Bean，UserServiceImpl 通过构造器注入
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
