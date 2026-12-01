package com.hutao.backend.modules.audit.model;

/**
 * 内容审核结果。
 *
 * <p>使用 record：不可变，两个字段足够表达"通过/不通过 + 原因"。
 *
 * @param passed 是否通过
 * @param reason 不通过的原因，通过时为 null
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public record AuditResult(boolean passed, String reason) {

    /**
     * 审核通过。
     *
     * @return 通过结果
     */
    public static AuditResult pass() {
        return new AuditResult(true, null);
    }

    /**
     * 审核不通过。
     *
     * @param reason 原因
     * @return 不通过结果
     */
    public static AuditResult reject(String reason) {
        return new AuditResult(false, reason);
    }
}
