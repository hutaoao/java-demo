package com.hutao.backend.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解，标在需要记录审计日志的方法上。
 *
 * <p>由 {@code OperationLogAspect} 拦截，记录方法耗时、参数、结果与异常。
 * 只标注"写操作"，读接口不必记日志。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Target(ElementType.METHOD)  // Java 标准注解：只能标在方法上
@Retention(RetentionPolicy.RUNTIME)  // Java 标准注解：运行时保留，AOP 才能通过反射读取
@Documented  // Java 标准注解：生成 Javadoc 时包含该注解
public @interface OperationLog {

    /** 模块名，如 article */
    String module() default "";

    /** 动作名，如 create */
    String action() default "";
}
