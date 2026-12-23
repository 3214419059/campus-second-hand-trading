package com.campus.secondhand.job;

import com.campus.secondhand.service.OrderService;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.DelayQueue;

/**
 * 订单延时任务处理器（使用阻塞 take 替代忙等，避免空转占用 CPU）
 */
@Slf4j
public class OrderTaskHandler {

    public static OrderService orderService = null;

    private static final DelayQueue<OrderTask> DELAY_QUEUE = new DelayQueue<>();

    public static void run() {
        Thread worker = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    OrderTask orderTask = DELAY_QUEUE.take();
                    if (orderService != null && orderTask.getOrderModel() != null) {
                        log.debug("延时订单任务触发: orderId={}", orderTask.getOrderModel().getId());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    log.warn("延时订单任务处理异常: {}", e.getMessage());
                }
            }
        }, "campus-order-delay-worker");
        worker.setDaemon(true);
        worker.start();
    }

    public static void addOrder(OrderTask o) {
        if (o != null) {
            DELAY_QUEUE.put(o);
        }
    }
}
