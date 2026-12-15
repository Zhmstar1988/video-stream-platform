-- V1__init.sql - video 视频分享主服务 (Seata AT Coordinator)
-- 原始表: shipinfenxiang (4库16表 ShardingSphere)
CREATE TABLE IF NOT EXISTS shipinfenxiang (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  shipinmingcheng varchar(200) DEFAULT NULL COMMENT '视频名称',
  leixing varchar(200) DEFAULT NULL COMMENT '类型',
  shipinjianjie longtext COMMENT '视频简介',
  shipinneirong longtext COMMENT '视频内容',
  ofangshizhang varchar(200) DEFAULT NULL COMMENT '播放时长',
  zaixianshipin varchar(200) DEFAULT NULL COMMENT '在线视频',
  aburiqi date DEFAULT NULL COMMENT '发布日期',
  engmian varchar(200) DEFAULT NULL COMMENT '封面',
  zhanghao varchar(200) DEFAULT NULL COMMENT '账号',
  xingming varchar(200) DEFAULT NULL COMMENT '姓名',
  sfsh varchar(200) DEFAULT '否' COMMENT '是否审核',
  shhf longtext COMMENT '审核回复',
  	humbsupnum int(11) DEFAULT 0 COMMENT '赞',
  crazilynum int(11) DEFAULT 0 COMMENT '踩',
  clicktime datetime DEFAULT NULL COMMENT '最近点击时间',
  clicknum int(11) DEFAULT 0 COMMENT '点击次数',
  status varchar(20) DEFAULT 'uploading' COMMENT '状态: uploading/published/blocked/deleted',
  ideo_url varchar(500) DEFAULT NULL COMMENT 'MinIO存储URL',
  	ags varchar(500) DEFAULT NULL COMMENT '标签',
  PRIMARY KEY (id),
  KEY idx_leixing (leixing),
  KEY idx_zhanghao (zhanghao),
  KEY idx_sfsh (sfsh),
  KEY idx_status (status),
  KEY idx_clicknum (clicknum DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频分享主表';

-- 评论表 (discussshipinfenxiang)
CREATE TABLE IF NOT EXISTS discussshipinfenxiang (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频分享评论表';

-- 收藏表 (storeup)
CREATE TABLE IF NOT EXISTS storeup (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  userid bigint(20) NOT NULL COMMENT '用户id',
  efid bigint(20) DEFAULT NULL COMMENT '收藏id',
  	ablename varchar(200) DEFAULT NULL COMMENT '表名',
  
ame varchar(200) NOT NULL COMMENT '收藏名称',
  picture varchar(200) NOT NULL COMMENT '收藏图片',
  PRIMARY KEY (id),
  KEY idx_userid (userid),
  KEY idx_refid_tablename (efid,	ablename)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';
