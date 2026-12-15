-- config 表 由 ops 服务管理
CREATE TABLE IF NOT EXISTS config (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  
ame varchar(100) NOT NULL COMMENT '配置参数名称',
  alue varchar(500) DEFAULT NULL COMMENT '配置参数值',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配置文件';
