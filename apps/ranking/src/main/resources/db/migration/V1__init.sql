-- V1__init.sql - ranking 视频排名
-- 原始表: shipinpaiming
CREATE TABLE IF NOT EXISTS shipinpaiming (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  shipinmingcheng varchar(200) DEFAULT NULL COMMENT '视频名称',
  leixing varchar(200) DEFAULT NULL COMMENT '类型',
  shipinjianjie longtext COMMENT '视频简介',
  ofangliang int(11) DEFAULT 0 COMMENT '播放量',
  ofangshizhang varchar(200) DEFAULT NULL COMMENT '播放时长',
  zaixianshipin varchar(200) DEFAULT NULL COMMENT '在线视频',
  abuzhe varchar(200) DEFAULT NULL COMMENT '发布者',
  aburiqi date DEFAULT NULL COMMENT '发布日期',
  engmian varchar(200) DEFAULT NULL COMMENT '封面',
  	humbsupnum int(11) DEFAULT 0 COMMENT '赞',
  crazilynum int(11) DEFAULT 0 COMMENT '踩',
  ank_score decimal(10,2) DEFAULT 0.00 COMMENT '排名分数',
  ank_time timestamp NULL DEFAULT NULL COMMENT '排名更新时间',
  PRIMARY KEY (id),
  KEY idx_bofangliang (ofangliang DESC),
  KEY idx_rank_score (ank_score DESC),
  KEY idx_leixing (leixing)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频排名';
