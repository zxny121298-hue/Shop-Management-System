package com.example.shop.task;

import com.example.shop.entity.Order;
import com.example.shop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCancelTask {

    private final OrderRepository orderRepository;
    private final com.example.shop.service.OrderService orderService;

    /**
     * 每1分钟执行一次，自动取消15分钟内未付款的订单
     */
    @Scheduled(fixedRate = 60000) // 60000毫秒 = 1分钟
    @Transactional
    public void cancelExpiredOrders() {
        try {
            // 计算15分钟前的时间
            LocalDateTime expireTime = LocalDateTime.now().minusMinutes(15);
            
            // 查询15分钟内未付款的订单
            List<Order> expiredOrders = orderRepository.findExpiredPendingOrders(expireTime);
            
            if (!expiredOrders.isEmpty()) {
                log.info("发现 {} 个超时未付款订单，开始自动取消", expiredOrders.size());
                
                for (Order order : expiredOrders) {
                    try {
                        orderService.cancelOrder(order.getId());
                        log.info("自动取消订单：{} (订单号: {})", order.getId(), order.getOrderNo());
                    } catch (Exception e) {
                        log.error("取消订单失败：{} (订单号: {})，错误：{}", 
                                order.getId(), order.getOrderNo(), e.getMessage());
                    }
                }
                
                log.info("完成自动取消订单，共取消 {} 个订单", expiredOrders.size());
            }
        } catch (Exception e) {
            log.error("自动取消订单任务执行失败", e);
        }
    }
}

