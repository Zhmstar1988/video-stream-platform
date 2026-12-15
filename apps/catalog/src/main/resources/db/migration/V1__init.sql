-- V1__init.sql - catalog 视频类型
-- 原始表: shipinleixing
CREATE TABLE IF NOT EXISTS shipinleixing (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  leixing varchar(200) DEFAULT NULL COMMENT '类型名称',
  description varchar(500) DEFAULT NULL COMMENT '类型描述',
  sort_order int(11) DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (id),
  UNIQUE KEY uk_leixing (leixing)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频类型';
