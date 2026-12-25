#!/usr/bin/env bash
# 备份 first_project 数据库，保留最近 7 天
# 用法：/data/backend/java-demo/backup-mysql.sh
set -euo pipefail

BACKUP_DIR=/data/backup/db/java-demo
mkdir -p "$BACKUP_DIR"

STAMP=$(date +%Y%m%d-%H%M%S)
docker exec java-demo-mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines --triggers first_project' \
  | gzip > "$BACKUP_DIR/first_project-$STAMP.sql.gz"

# 清理 7 天前的备份
find "$BACKUP_DIR" -name 'first_project-*.sql.gz' -mtime +7 -delete

echo "backup ok: $BACKUP_DIR/first_project-$STAMP.sql.gz"
