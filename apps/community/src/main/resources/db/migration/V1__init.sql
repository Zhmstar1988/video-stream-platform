-- V1__init.sql - community 社区论坛
-- 原始表: forum, messages, discussshipinpaiming
CREATE TABLE IF NOT EXISTS orum (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  	itle varchar(200) DEFAULT NULL COMMENT '帖子标题',
  content longtext NOT NULL COMMENT '帖子内容',
  parentid bigint(20) DEFAULT NULL COMMENT '父节点id',
  userid bigint(20) NOT NULL COMMENT '用户id',
  username varchar(200) DEFAULT NULL COMMENT '用户名',
  isdone varchar(200) DEFAULT NULL COMMENT '状态',
  iew_count int(11) DEFAULT 0 COMMENT '浏览量',
  eply_count int(11) DEFAULT 0 COMMENT '回复数',
  last_reply_time timestamp NULL DEFAULT NULL COMMENT '最后回复时间',
  PRIMARY KEY (id),
  KEY idx_parentid (parentid),
  KEY idx_userid (userid),
  KEY idx_addtime (ddtime DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交流论坛';

CREATE TABLE IF NOT EXISTS messages (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  userid bigint(20) NOT NULL COMMENT '留言人id',
  username varchar(200) DEFAULT NULL COMMENT '用户名',
  content longtext NOT NULL COMMENT '留言内容',
  eply longtext COMMENT '回复内容',
  eply_time timestamp NULL DEFAULT NULL COMMENT '回复时间',
  PRIMARY KEY (id),
  KEY idx_userid (userid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言板';

CREATE TABLE IF NOT EXISTS discussshipinpaiming (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  efid bigint(20) NOT NULL COMMENT '关联表id',
  userid bigint(20) NOT NULL COMMENT '用户id',
  
ickname varchar(200) DEFAULT NULL COMMENT '用户名',
  content longtext NOT NULL COMMENT '评论内容',
  eply longtext COMMENT '回复内容',
  PRIMARY KEY (id),
  KEY idx_refid (efid),
  KEY idx_userid (userid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频排名评论表';
