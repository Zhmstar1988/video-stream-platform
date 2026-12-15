-- V1__init.sql - upload 视频上传服务
-- 原始表扩展: 视频上传元数据
CREATE TABLE IF NOT EXISTS shipin_upload_record (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  ile_name varchar(200) NOT NULL COMMENT '文件名',
  original_name varchar(200) DEFAULT NULL COMMENT '原始文件名',
  ile_size bigint(20) DEFAULT 0 COMMENT '文件大小(bytes)',
  content_type varchar(100) DEFAULT NULL COMMENT 'MIME类型',
  ucket_name varchar(100) DEFAULT NULL COMMENT 'MinIO bucket',
  object_key varchar(500) DEFAULT NULL COMMENT 'MinIO object key',
  url varchar(500) DEFAULT NULL COMMENT '访问URL',
  duration varchar(50) DEFAULT NULL COMMENT '时长(秒)',
  width int(11) DEFAULT 0 COMMENT '宽度',
  height int(11) DEFAULT 0 COMMENT '高度',
  upload_user_id bigint(20) DEFAULT NULL COMMENT '上传用户',
  status varchar(20) DEFAULT 'uploading' COMMENT 'uploading/processing/completed/failed',
  error_msg varchar(500) DEFAULT NULL COMMENT '错误信息',
  PRIMARY KEY (id),
  KEY idx_upload_user (upload_user_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频上传记录';

-- Seata undo_log (participant)
CREATE TABLE IF NOT EXISTS undo_log (
    id bigint(20) NOT NULL AUTO_INCREMENT,
    branch_id bigint(20) NOT NULL,
    xid varchar(128) NOT NULL,
    context varchar(128) NOT NULL,
    rollback_info longblob NOT NULL,
    log_status int(11) NOT NULL,
    log_created timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    log_modified timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY ux_branch_id (branch_id),
    KEY idx_xid (xid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Seata undo_log';
