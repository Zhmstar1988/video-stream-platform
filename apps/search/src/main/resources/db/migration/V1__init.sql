-- V1__init.sql - search 搜索服务 (存储 ES 索引元数据, 搜索不依赖 MySQL)
CREATE TABLE IF NOT EXISTS es_sync_log (
  id bigint(20) NOT NULL AUTO_INCREMENT,
  index_name varchar(100) NOT NULL COMMENT 'ES索引名',
  doc_id varchar(100) NOT NULL COMMENT '文档ID',
  ction varchar(20) NOT NULL COMMENT 'index/update/delete',
  payload longtext COMMENT 'JSON文档',
  status varchar(20) DEFAULT 'pending' COMMENT 'pending/done/failed',
  etry_count int(11) DEFAULT 0,
  
ext_retry_time timestamp NULL DEFAULT NULL,
  create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_status (status),
  KEY idx_next_retry (
ext_retry_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ES同步日志';
