package com.hutao.backend.modules.operationlog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hutao.backend.modules.operationlog.entity.OperationLog;

/**
 * 操作日志数据访问层。
 *
 * <p>继承 {@link BaseMapper} 获得单表增删改查，日志只用到 insert 和查询。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
