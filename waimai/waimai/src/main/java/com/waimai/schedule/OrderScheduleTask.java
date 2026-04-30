package com.waimai.schedule;

import com.waimai.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderScheduleTask {

    private static final Logger logger = LoggerFactory.getLogger(OrderScheduleTask.class);

    @Autowired
    private OrderService orderService;

    /** 待收货超过该小时数自动变为已完成，默认 2，可由配置 waimai.order.auto-confirm-receipt-hours 覆盖 */
    @Value("${waimai.order.auto-confirm-receipt-hours:2}")
    private int autoConfirmReceiptHours;

    /** 接单后超过该小时数仍未送达则标记为配送超时(6)，默认 1 */
    @Value("${waimai.order.delivery-timeout-hours:1}")
    private int deliveryTimeoutHours;

    /**
     * 定时任务：每5分钟执行一次，自动确认超过配置时长仍处于待收货的订单
     * cron 表达式：0 0/5 * * * ? 表示每隔5分钟执行一次
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void autoConfirmReceipt() {
        logger.info("开始执行自动确认收货定时任务（超时 {} 小时）...", autoConfirmReceiptHours);
        try {
            int count = orderService.autoConfirmReceipt(autoConfirmReceiptHours);
            if (count > 0) {
                logger.info("自动确认收货成功，共处理 {} 个订单", count);
            } else {
                logger.info("没有需要自动确认收货的订单");
            }
        } catch (Exception e) {
            logger.error("自动确认收货定时任务执行失败", e);
        }
    }

    /**
     * 每 5 分钟：配送中超时未送达的订单标记为状态 6
     */
    @Scheduled(cron = "0 2/5 * * * ?")
    public void markDeliveryTimeout() {
        try {
            int n = orderService.markDeliveryOverdue(deliveryTimeoutHours);
            if (n > 0) {
                logger.info("配送超时标记完成，共 {} 单（阈值 {} 小时）", n, deliveryTimeoutHours);
            }
        } catch (Exception e) {
            logger.error("配送超时定时任务失败", e);
        }
    }
}
