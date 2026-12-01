package com.hutao.backend.framework.aspect;

import com.hutao.backend.common.annotation.OperationLog;
import com.hutao.backend.common.model.Result;
import com.hutao.backend.modules.operationlog.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 操作日志切面。
 *
 * <p>拦截标注了 {@link OperationLog} 的方法，记录方法耗时、参数、结果；
 * 成功和失败都会写一条日志，失败时把异常继续抛出，不影响原有异常流程。
 *
 * <p>日志写入在业务事务之外：审计日志允许"业务成功但日志失败"，
 * 而发布文章那种必须与业务同事务的日志，仍写在 Service 里（见 {@code ArticleServiceImpl.publish}）。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Aspect  // AspectJ：声明这是一个切面
@Component  // Spring：注册为 Bean，由 AOP 自动代理
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
public class OperationLogAspect {

    /** 日志内容最大长度，与 operation_log.content 的列长度一致 */
    private static final int MAX_CONTENT_LENGTH = 500;

    private final OperationLogService operationLogService;

    /**
     * 环绕通知：方法执行前后都能拿到信息。
     *
     * @param joinPoint    连接点，可获取方法签名和参数、执行原方法
     * @param operationLog 方法上的注解实例，可读取 module/action
     * @return 原方法的返回值
     * @throws Throwable 原方法抛出的异常，原样抛出
     */
    @Around("@annotation(operationLog)")  // Spring AOP：拦截所有带 @OperationLog 的方法
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();  // 执行原方法
            record(operationLog, joinPoint, result, System.currentTimeMillis() - start, null);
            return result;
        } catch (Throwable e) {
            record(operationLog, joinPoint, null, System.currentTimeMillis() - start, e);
            throw e;  // 继续抛出，交给全局异常处理器
        }
    }

    /**
     * 组装并写入一条操作日志。
     *
     * @param annotation 方法上的注解
     * @param joinPoint  连接点
     * @param result     返回值，失败时为 null
     * @param cost       耗时（毫秒）
     * @param error      异常，成功时为 null
     */
    private void record(OperationLog annotation, ProceedingJoinPoint joinPoint,
                        Object result, long cost, Throwable error) {
        String content = String.format("%s.%s 耗时=%dms, 参数=%s, 结果=%s%s",
                joinPoint.getSignature().getDeclaringType().getSimpleName(),
                joinPoint.getSignature().getName(),
                cost,
                Arrays.toString(joinPoint.getArgs()),
                describeResult(result),
                error == null ? "" : ", 异常=" + error.getMessage());
        operationLogService.record(
                annotation.module(),
                error == null ? annotation.action() : annotation.action() + ":fail",
                extractTargetId(joinPoint.getArgs(), result),
                truncate(content, MAX_CONTENT_LENGTH));
    }

    /**
     * 从参数或返回值里提取目标 id，提取不到返回 null。
     *
     * @param args   方法参数
     * @param result 返回值
     * @return 目标 id 或 null
     */
    private Long extractTargetId(Object[] args, Object result) {
        for (Object arg : args) {
            if (arg instanceof Long id) {
                return id;
            }
        }
        if (result instanceof Result<?> r && r.getData() instanceof Number n) {
            return n.longValue();
        }
        return null;
    }

    /**
     * 把 Result 转成可读文本，其他类型直接 toString。
     *
     * @param result 返回值
     * @return 可读文本
     */
    private String describeResult(Object result) {
        if (result instanceof Result<?> r) {
            return "code=" + r.getCode() + ", data=" + r.getData();
        }
        return String.valueOf(result);
    }

    /**
     * 截断超长内容，避免超过数据库列长度。
     *
     * @param text      原文
     * @param maxLength 最大长度
     * @return 截断后的文本
     */
    private String truncate(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }
}
