-- V1__init.sql - user 用户中心
-- 原始表: yonghu
CREATE TABLE IF NOT EXISTS yonghu (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  zhanghao varchar(200) NOT NULL COMMENT '账号',
  mima varchar(200) NOT NULL COMMENT '密码',
  xingming varchar(200) NOT NULL COMMENT '姓名',
  xingbie varchar(200) DEFAULT NULL COMMENT '性别',
  shouji varchar(200) DEFAULT NULL COMMENT '手机',
  youxiang varchar(200) DEFAULT NULL COMMENT '邮箱',
  shenfenzheng varchar(200) DEFAULT NULL COMMENT '身份证',
  level int(11) DEFAULT 1 COMMENT '等级',
  points int(11) DEFAULT 0 COMMENT '积分',
  vatar_url varchar(500) DEFAULT NULL COMMENT '头像URL',
  status varchar(20) DEFAULT 'normal' COMMENT '状态',
  PRIMARY KEY (id),
  UNIQUE KEY uk_zhanghao (zhanghao),
  KEY idx_shouji (shouji)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';
