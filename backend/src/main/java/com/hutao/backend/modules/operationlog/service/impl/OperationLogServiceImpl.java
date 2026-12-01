package com.hutao.backend.modules.operationlog.service.impl;

import com.hutao.backend.modules.operationlog.entity.OperationLog;
import com.hutao.backend.modules.operationlog.mapper.OperationLogMapper;
import com.hutao.backend.modules.operationlog.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 操作日志业务实现。
 *
 * <p>只负责组装实体并插入；createBy/createTime 由 {@code MyMetaObjectHandler} 自动填充。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Service  // Spring：注册为业务层 Bean
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public void record(String module, String action, Long targetId, String content) {
        OperationLog log = new OperationLog();
        log.setModule(module);
        log.setAction(action);
        log.setTargetId(targetId);
        log.setContent(content);
        operationLogMapper.insert(log);  // MyBatis-Plus：单表插入
    }
}
