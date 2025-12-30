package com.example.shop.service;

import com.example.shop.entity.Order;
import com.example.shop.entity.OrderItem;
import com.example.shop.entity.Product;
import com.example.shop.entity.User;
import com.example.shop.repository.OrderRepository;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public Page<Order> getOrders(Long userId, String status, LocalDateTime startDate, 
                                  LocalDateTime endDate, Integer page, Integer pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        
        Order.Status statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = Order.Status.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // 忽略无效的状态值
            }
        }
        
        return orderRepository.findByFilters(userId, statusEnum, startDate, endDate, pageable);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
    }

    @Transactional
    public Order createOrder(Long userId, List<Map<String, Object>> items) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Order order = Order.builder()
                .user(user)
                .status(Order.Status.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            Integer quantity = Integer.valueOf(item.get("quantity").toString());

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("商品不存在: " + productId));

            if (product.getStock() < quantity) {
                throw new RuntimeException("商品库存不足: " + product.getName());
            }

            BigDecimal itemPrice = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(itemPrice);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(quantity)
                    .price(product.getPrice())
                    .productName(product.getName())
                    .build();

            order.getItems().add(orderItem);
            
            // 减少库存
            product.setStock(product.getStock() - quantity);
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        
        // 刷新订单以加载关联数据
        orderRepository.flush();
        
        // 重新查询订单以获取完整数据（包括orderNo）
        return orderRepository.findById(savedOrder.getId())
                .orElseThrow(() -> new RuntimeException("订单保存失败"));
    }

    @Transactional
    public Order payOrder(Long id) {
        Order order = getOrderById(id);
        if (order.getStatus() != Order.Status.PENDING) {
            throw new RuntimeException("只能支付待付款的订单");
        }
        order.setStatus(Order.Status.PAID);
        return orderRepository.save(order);
    }

    @Transactional
    public Order receiveOrder(Long id) {
        Order order = getOrderById(id);
        if (order.getStatus() != Order.Status.SHIPPED) {
            throw new RuntimeException("只能签收已发货的订单");
        }
        order.setStatus(Order.Status.COMPLETED);
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrderStatus(Long id, Order.Status status) {
        Order order = getOrderById(id);
        Order.Status oldStatus = order.getStatus();
        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Transactional
    public void cancelOrder(Long id) {
        Order order = getOrderById(id);
        if (order.getStatus() == Order.Status.COMPLETED || order.getStatus() == Order.Status.SHIPPED) {
            throw new RuntimeException("无法取消已发货或已完成的订单");
        }
        
        // 恢复库存
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }
        
        order.setStatus(Order.Status.CANCELLED);
        orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}

