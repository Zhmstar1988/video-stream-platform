-- V1__init.sql - payment 支付服务
CREATE TABLE IF NOT EXISTS payment_order (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  ddtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  order_no varchar(64) NOT NULL COMMENT '订单号',
  user_id bigint(20) NOT NULL COMMENT '用户ID',
  mount decimal(10,2) NOT NULL COMMENT '支付金额',
  currency varchar(10) DEFAULT 'CNY' COMMENT '货币',
  channel varchar(20) NOT NULL COMMENT '渠道: alipay/wechat',
  status varchar(20) DEFAULT 'pending' COMMENT 'pending/paid/refunded/cancelled',
  pay_time timestamp NULL DEFAULT NULL COMMENT '支付时间',
  	rade_no varchar(128) DEFAULT NULL COMMENT '第三方交易号',
  efund_amount decimal(10,2) DEFAULT 0.00 COMMENT '已退款金额',
  efund_time timestamp NULL DEFAULT NULL COMMENT '退款时间',
  subject varchar(200) DEFAULT NULL COMMENT '商品描述',
  
otify_url varchar(500) DEFAULT NULL COMMENT '回调地址',
  extra json DEFAULT NULL COMMENT '扩展字段',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_user_status (user_id,status),
  KEY idx_trade_no (	rade_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付订单';

CREATE TABLE IF NOT EXISTS econciliation_record (
  id bigint(20) NOT NULL AUTO_INCREMENT,
  econcile_date date NOT NULL COMMENT '对账日期',
  channel varchar(20) NOT NULL COMMENT '渠道',
  	otal_count int(11) DEFAULT 0,
  	otal_amount decimal(12,2) DEFAULT 0.00,
  diff_count int(11) DEFAULT 0 COMMENT '差异数',
  diff_amount decimal(12,2) DEFAULT 0.00 COMMENT '差异金额',
  status varchar(20) DEFAULT 'pending' COMMENT 'pending/done',
  create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_date_channel (econcile_date,channel)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='T+1对账记录';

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
