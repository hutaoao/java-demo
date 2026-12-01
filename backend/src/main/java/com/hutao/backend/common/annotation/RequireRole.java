package com.hutao.backend.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色校验注解，标在需要限制角色的方法上。
 *
 * <p>由 {@code RoleAspect} 在方法执行前校验；当前角色不匹配时抛 2003。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Target(ElementType.METHOD)  // Java 标准注解：只能标在方法上
@Retention(RetentionPolicy.RUNTIME)  // Java 标准注解：运行时保留，AOP 才能读取
@Documented  // Java 标准注解：生成 Javadoc 时包含
public @interface RequireRole {

    /** 允许访问的角色，满足任意一个即可 */
    String[] value();
}
