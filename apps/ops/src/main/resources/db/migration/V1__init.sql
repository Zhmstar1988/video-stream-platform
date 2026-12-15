-- V1__init.sql - ops 运维服务
CREATE TABLE IF NOT EXISTS system_config (
  id bigint(20) NOT NULL AUTO_INCREMENT,
  config_key varchar(100) NOT NULL COMMENT '配置键',
  config_value text COMMENT '配置值',
  description varchar(500) DEFAULT NULL,
  update_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置';

CREATE TABLE IF NOT EXISTS emergency_log (
  id bigint(20) NOT NULL AUTO_INCREMENT,
  ction varchar(50) NOT NULL COMMENT 'stop_service/rollback/force_shutdown',
  operator varchar(100) NOT NULL,
  	arget_service varchar(100) DEFAULT NULL,
  eason varchar(500) DEFAULT NULL,
  create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='紧急操作日志';

-- 初始化 config 表
INSERT INTO system_config (config_key, config_value, description) VALUES
('system.status', 'normal', '系统状态: normal/degraded/maintenance'),
('system.stop_flag', 'false', '紧急停服标志'),
('rate_limit.login_qps', '10', '登录接口限流'),
('rate_limit.normal_qps', '60', '普通接口限流');
