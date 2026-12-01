package com.hutao.backend.modules.demo.service;

import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import com.hutao.backend.modules.article.entity.Article;
import com.hutao.backend.modules.article.mapper.ArticleMapper;
import com.hutao.backend.modules.operationlog.entity.OperationLog;
import com.hutao.backend.modules.operationlog.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 事务演示服务（教学用，后续可删除）。
 *
 * <p>用同一段"更新文章 + 写日志"的流程，演示三种结果：
 * 正常提交、抛异常回滚、异常被 catch 吞掉导致不回滚。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Service  // Spring：注册为 Bean，@Transactional 才会由代理生效
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
public class TransactionDemoService {

    private static final Logger log = LoggerFactory.getLogger(TransactionDemoService.class);

    private final ArticleMapper articleMapper;
    private final OperationLogMapper operationLogMapper;

    /**
     * 更新文章后抛异常：验证事务回滚（两步都不生效）。
     *
     * @param id 文章 id
     */
    @Transactional(rollbackFor = Exception.class)  // Spring：声明式事务，受检异常也回滚
    public void publishAndFail(Long id) {
        updateStatus(id);
        insertLog(id, "publish-fail");
        throw new IllegalStateException("模拟异常：验证事务回滚");
    }

    /**
     * 更新文章后异常被 catch 吞掉：验证事务不会回滚（两步都提交）。
     *
     * @param id 文章 id
     */
    @Transactional(rollbackFor = Exception.class)  // Spring：声明式事务
    public void publishAndSwallow(Long id) {
        updateStatus(id);
        try {
            throw new IllegalStateException("模拟异常：被 catch 吞掉");
        } catch (Exception e) {
            // 吞掉异常：Spring 感知不到异常，事务不会标记回滚
            log.warn("异常被吞掉，事务不会回滚：{}", e.getMessage());
        }
        insertLog(id, "publish-swallow");
    }

    /**
     * 把文章状态改为已发布。
     *
     * @param id 文章 id
     */
    private void updateStatus(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        Article update = new Article();
        update.setId(id);
        update.setStatus(1);
        articleMapper.updateById(update);
    }

    /**
     * 写一条操作日志。
     *
     * @param id     文章 id
     * @param action 动作
     */
    private void insertLog(Long id, String action) {
        OperationLog log = new OperationLog();
        log.setModule("article");
        log.setAction(action);
        log.setTargetId(id);
        log.setContent("事务演示：" + action);
        operationLogMapper.insert(log);
    }
}
