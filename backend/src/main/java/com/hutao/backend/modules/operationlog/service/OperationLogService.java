package com.hutao.backend.modules.operationlog.service;

/**
 * 操作日志业务接口。
 *
 * <p>其他模块通过它写日志，不直接依赖 {@code OperationLogMapper}，保持模块间只通过 Service 通信。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public interface OperationLogService {

    /**
     * 记录一条操作日志。
     *
     * @param module   模块，如 article
     * @param action   动作，如 publish
     * @param targetId 目标对象 id
     * @param content  描述
     */
    void record(String module, String action, Long targetId, String content);
}
