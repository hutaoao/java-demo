-- 初始化脚本：MySQL 容器首次启动时自动执行
-- 生产环境不要这样建库建表，应使用 Flyway / Liquibase 管理版本化迁移。

USE first_project;

CREATE TABLE IF NOT EXISTS article (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(100) NOT NULL COMMENT '标题',
    content     TEXT                  COMMENT '正文',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0 草稿，1 已发布',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删除，1 已删除',
    version     INT          NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    create_by   VARCHAR(50)           COMMENT '创建人',
    create_time DATETIME              COMMENT '创建时间',
    update_by   VARCHAR(50)           COMMENT '更新人',
    update_time DATETIME              COMMENT '更新时间',
    remark      VARCHAR(255)          COMMENT '备注',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '文章表';

CREATE TABLE IF NOT EXISTS operation_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    module      VARCHAR(50)  NOT NULL COMMENT '模块',
    action      VARCHAR(50)  NOT NULL COMMENT '动作',
    target_id   BIGINT                COMMENT '目标 id',
    content     VARCHAR(500)          COMMENT '描述',
    create_by   VARCHAR(50)           COMMENT '操作人',
    create_time DATETIME              COMMENT '操作时间',
    update_by   VARCHAR(50)           COMMENT '更新人',
    update_time DATETIME              COMMENT '更新时间',
    remark      VARCHAR(255)          COMMENT '备注',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '操作日志表';
