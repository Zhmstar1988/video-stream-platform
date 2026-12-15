package com.video.core.result;

/**
 * 错误码枚举 - 60+ 错误码
 */
public enum ErrorCode {
    // 基础 1xx
    SUCCESS(200, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "方法不允许"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),

    // 认证 10xx
    AUTH_TOKEN_INVALID(1001, "Token无效"),
    AUTH_TOKEN_EXPIRED(1002, "Token已过期"),
    AUTH_TOKEN_EMPTY(1003, "Token为空"),
    AUTH_USER_NOT_EXIST(1004, "用户不存在"),
    AUTH_PASSWORD_ERROR(1005, "密码错误"),
    AUTH_ROLE_FORBIDDEN(1006, "角色权限不足"),
    AUTH_RISK_BLOCKED(1007, "账号风控锁定"),
    AUTH_LOGIN_FAILED_TOO_MANY(1008, "登录失败次数过多,请稍后再试"),

    // 用户 11xx
    USER_ACCOUNT_EXIST(1101, "账号已存在"),
    USER_ACCOUNT_NOT_EXIST(1102, "账号不存在"),
    USER_PASSWORD_TOO_WEAK(1103, "密码强度不足"),
    USER_EMAIL_INVALID(1104, "邮箱格式错误"),
    USER_PHONE_INVALID(1105, "手机号格式错误"),
    USER_LEVEL_EXCEED(1106, "等级不足"),

    // 视频 20xx
    VIDEO_NOT_EXIST(2001, "视频不存在"),
    VIDEO_UPLOAD_FAILED(2002, "视频上传失败"),
    VIDEO_FORMAT_INVALID(2003, "视频格式不支持"),
    VIDEO_SIZE_EXCEED(2004, "视频大小超限"),
    VIDEO_APPROVAL_PENDING(2005, "视频待审核"),
    VIDEO_APPROVAL_REJECTED(2006, "视频审核未通过"),
    VIDEO_STATUS_INVALID(2007, "视频状态异常"),

    // 视频类型 21xx
    VIDEO_CATEGORY_EXIST(2101, "视频类型已存在"),
    VIDEO_CATEGORY_NOT_EXIST(2102, "视频类型不存在"),
    VIDEO_CATEGORY_IN_USE(2103, "视频类型被使用中"),

    // 排名 22xx
    RANKING_NOT_EXIST(2201, "排名记录不存在"),
    RANKING_COMPUTE_ERROR(2202, "排名计算异常"),

    // 收藏 23xx
    STOREUP_EXIST(2301, "已收藏"),
    STOREUP_NOT_EXIST(2302, "收藏不存在"),

    // 论坛 30xx
    FORUM_POST_NOT_EXIST(3001, "帖子不存在"),
    FORUM_POST_DELETED(3002, "帖子已删除"),
    FORUM_REPLY_NOT_EXIST(3003, "回复不存在"),

    // 消息 31xx
    MESSAGE_NOT_EXIST(3101, "消息不存在"),
    MESSAGE_SEND_FAILED(3102, "消息发送失败"),

    // 公告 40xx
    NOTICE_NOT_EXIST(4001, "公告不存在"),

    // 支付 50xx
    PAYMENT_ORDER_NOT_EXIST(5001, "支付订单不存在"),
    PAYMENT_AMOUNT_ERROR(5002, "支付金额错误"),
    PAYMENT_SIGNATURE_ERROR(5003, "支付签名错误"),
    PAYMENT_STATUS_INVALID(5004, "支付状态异常"),
    REFUND_AMOUNT_EXCEED(5005, "退款金额超限"),

    // 存储 60xx
    STORAGE_UPLOAD_FAILED(6001, "文件上传失败"),
    STORAGE_DOWNLOAD_FAILED(6002, "文件下载失败"),
    STORAGE_NOT_FOUND(6003, "文件不存在"),

    // 搜索 70xx
    SEARCH_QUERY_EMPTY(7001, "搜索关键词为空"),
    SEARCH_ENGINE_ERROR(7002, "搜索引擎异常"),

    // 分布式事务 90xx
    TRANSACTION_TIMEOUT(9001, "分布式事务超时"),
    TRANSACTION_ROLLBACK(9002, "分布式事务回滚"),
    FEIGN_CALL_FAILED(9003, "远程调用失败"),
    CIRCUIT_BREAKER_OPEN(9004, "熔断器打开"),

    // 参数校验 91xx
    PARAM_NULL(9101, "参数不能为空"),
    PARAM_INVALID(9102, "参数格式不正确"),
    PARAM_OUT_OF_RANGE(9103, "参数超出范围");

    private final Integer code;
    private final String msg;

    ErrorCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() { return code; }
    public String getMsg() { return msg; }
}
