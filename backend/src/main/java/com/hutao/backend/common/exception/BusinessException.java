package com.hutao.backend.common.exception;

import lombok.Getter;

/**
 * 业务异常，用于表达"可预期"的错误。
 *
 * <p>与系统异常的区别：业务异常是代码主动抛出的、能给出明确提示的错误（如"用户名已存在"），
 * 由全局异常处理器转成 {@code Result}；系统异常是意料之外的 bug，记日志并返回兜底提示。
 *
 * <p>类比前端：相当于主动 {@code throw new Error('提示文案')} 的那类错误。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：为 code 字段生成 getter，全局异常处理器要读取它
public class BusinessException extends RuntimeException {

    /** 业务状态码 */
    private final int code;

    /**
     * 使用错误码自带的默认消息。
     *
     * @param errorCode 错误码枚举
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    /**
     * 使用错误码的 code，但覆盖提示消息。
     *
     * @param errorCode 错误码枚举
     * @param message   自定义提示
     */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }

    /**
     * 完全自定义 code 与消息。
     *
     * @param code    业务状态码
     * @param message 自定义提示
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
