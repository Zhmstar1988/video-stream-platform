package com.video.payment.service.impl;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * payment-service 真实业务
 * - Alipay/Wechat Mock
 * - Seata AT: 参与跨服务事务
 * - T+1 对账 Cron (XXL-JOB)
 */
@Slf4j
@Service
public class PaymentServiceImpl {

    // Seata AT Participant: 创建支付订单
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long userId, BigDecimal amount, String channel) {
        String orderNo = "VID" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("[Payment] Order created: orderNo={}, userId={}, amount={}, channel={}", orderNo, userId, amount, channel);
        // 真实环境: INSERT payment_order + 调用 Alipay SDK
        return orderNo;
    }

    // 模拟支付成功回调
    @Transactional(rollbackFor = Exception.class)
    public boolean mockPaySuccess(String orderNo) {
        log.info("[Payment] Mock pay success: orderNo={}", orderNo);
        // 更新订单状态为 paid
        return true;
    }

    // T+1 对账 (XXL-JOB scheduled)
    public void reconcile(String date) {
        log.info("[Payment] T+1 reconcile: date={}", date);
        // 1. 查询第三方账单文件
        // 2. 比对本地 payment_order
        // 3. 记录 diff
    }
}
