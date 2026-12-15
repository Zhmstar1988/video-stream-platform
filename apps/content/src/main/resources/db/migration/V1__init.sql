-- V1__init.sql - content 平台公告 + 热门榜单
-- 原始表: pingtaigonggao
CREATE TABLE IF NOT EXISTS pingtaigonggao (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  iaoti varchar(200) DEFAULT NULL COMMENT '标题',
  
eirong longtext COMMENT '内容',
  aburen varchar(200) DEFAULT NULL COMMENT '发布人',
  aburiqi date DEFAULT NULL COMMENT '发布日期',
  	upian varchar(200) DEFAULT NULL COMMENT '图片',
  status varchar(20) DEFAULT 'published' COMMENT '状态',
  iew_count int(11) DEFAULT 0 COMMENT '浏览量',
  PRIMARY KEY (id),
  KEY idx_faburiqi (aburiqi DESC),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台公告';
