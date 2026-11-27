package com.hutao.backend.common.model;

import com.hutao.backend.common.exception.ErrorCode;
import lombok.Getter;

import java.io.Serializable;

/**
 * 统一响应体，所有 Controller 都返回它。
 *
 * <p>成功与失败共用同一结构，靠 code 区分：0 表示成功，其余见 {@link ErrorCode}。
 * 前端只需在响应拦截器里解一层，就能拿到 data 或错误提示。
 *
 * <p>类比前端：相当于 axios 响应拦截器里统一拆的 {@code {code, message, data}}。
 *
 * @param <T> 业务数据类型
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：为下面 4 个字段生成 getter，Jackson 序列化时按 getter 取值
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 业务状态码，0 表示成功 */
    private final int code;

    /** 提示信息，成功固定为 success，失败为具体原因 */
    private final String message;

    /** 业务数据，失败时为 null */
    private final T data;

    /** 服务端时间戳（毫秒），便于前端排查时序问题 */
    private final long timestamp;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功且无数据，例如删除成功。
     *
     * @param <T> 数据类型
     * @return 成功的响应体
     */
    public static <T> Result<T> ok() {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), null);
    }

    /**
     * 成功并携带数据。
     *
     * @param data 业务数据
     * @param <T>  数据类型
     * @return 成功的响应体
     */
    public static <T> Result<T> ok(T data) {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data);
    }

    /**
     * 按错误码返回失败。
     *
     * @param errorCode 错误码枚举
     * @param <T>       数据类型
     * @return 失败的响应体
     */
    public static <T> Result<T> fail(ErrorCode errorCode) {
        return new Result<>(errorCode.getCode(), errorCode.getMessage(), null);
    }

    /**
     * 自定义码与消息返回失败，用于错误码枚举覆盖不到的动态场景。
     *
     * @param code    业务状态码
     * @param message 提示信息
     * @param <T>     数据类型
     * @return 失败的响应体
     */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }
}
