package com.hutao.backend.common.exception;

import lombok.Getter;

/**
 * 业务错误码，按区间分段管理。
 *
 * <p>区间约定：
 * <ul>
 *   <li>0：成功；</li>
 *   <li>1000-1999：参数校验；</li>
 *   <li>2000-2999：认证授权；</li>
 *   <li>3000-3999：业务逻辑；</li>
 *   <li>5000-5999：系统异常。</li>
 * </ul>
 *
 * <p>前端可按区间做统一处理，例如 2000 段统一跳登录页。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：为枚举的 code/message 字段生成 getter
public enum ErrorCode {

    /** 成功 */
    SUCCESS(0, "success"),

    /** 参数校验失败，例如必填项为空、数值越界 */
    PARAM_ERROR(1000, "参数校验失败"),

    /** 未登录或登录已过期 */
    UNAUTHORIZED(2001, "未登录或登录已过期"),

    /** token 无效 */
    TOKEN_INVALID(2002, "token 无效"),

    /** 已登录但权限不足 */
    FORBIDDEN(2003, "没有权限"),

    /** 登录失败：用户名或密码错误 */
    LOGIN_FAILED(2004, "用户名或密码错误"),

    /** 账号被禁用 */
    USER_DISABLED(2005, "账号已被禁用"),

    /** 通用业务失败，具体原因用自定义消息覆盖 */
    BUSINESS_ERROR(3000, "业务处理失败"),

    /** 查询/操作的数据不存在 */
    DATA_NOT_FOUND(3001, "数据不存在"),

    /** 并发修改冲突：乐观锁版本不一致 */
    CONCURRENT_UPDATE(3002, "数据已被他人修改，请刷新后重试"),

    /** 注册时用户名已存在 */
    USERNAME_EXISTS(3003, "用户名已存在"),

    /** 内容审核未通过 */
    AUDIT_REJECTED(3004, "内容审核未通过"),

    /** 未预期的系统异常，不向前端暴露细节 */
    SYSTEM_ERROR(5000, "系统繁忙，请稍后再试");

    /** 业务状态码 */
    private final int code;

    /** 默认提示信息 */
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
