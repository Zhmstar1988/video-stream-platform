-- V1__init.sql - auth 认证服务
-- 原始表: token, users
CREATE TABLE IF NOT EXISTS 	oken (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  userid bigint(20) NOT NULL COMMENT '用户id',
  username varchar(100) NOT NULL COMMENT '用户名',
  	ablename varchar(100) DEFAULT NULL COMMENT '表名',
  ole varchar(100) DEFAULT NULL COMMENT '角色',
  	oken varchar(200) NOT NULL COMMENT 'token值',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  expiratedtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '过期时间',
  PRIMARY KEY (id),
  KEY idx_userid (userid),
  KEY idx_token (	oken)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='token表';

CREATE TABLE IF NOT EXISTS users (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  username varchar(100) NOT NULL COMMENT '用户名',
  password varchar(100) NOT NULL COMMENT '密码',
  ole varchar(100) DEFAULT '管理员' COMMENT '角色',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员用户表';

-- 风控: 登录失败记录
CREATE TABLE IF NOT EXISTS login_attempt (
  id bigint(20) NOT NULL AUTO_INCREMENT,
  username varchar(100) NOT NULL,
  ip varchar(64) DEFAULT NULL,
  ttempt_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  success tinyint(1) DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_username_ip (username,ip)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录尝试记录';
