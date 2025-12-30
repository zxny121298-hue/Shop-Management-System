package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.common.PageResponse;
import com.example.shop.entity.Order;
import com.example.shop.entity.User;
import com.example.shop.repository.UserRepository;
import com.example.shop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    @GetMapping
    public ApiResponse<PageResponse<Order>> getOrders(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return ApiResponse.error(401, "未授权，请先登录");
        }
        
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 检查是否为管理员
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        // 如果不是管理员，强制使用当前用户的ID
        if (!isAdmin) {
            userId = currentUser.getId();
        }
        
        Page<Order> orderPage = orderService.getOrders(
                userId, status, startDate, endDate, page, pageSize);
        PageResponse<Order> response = PageResponse.of(
                orderPage.getContent(),
                orderPage.getTotalElements(),
                page,
                pageSize
        );
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}")
    public ApiResponse<Order> getOrderById(@PathVariable Long id) {
        // 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return ApiResponse.error(401, "未授权，请先登录");
        }
        
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 检查是否为管理员
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        Order order = orderService.getOrderById(id);
        
        // 如果不是管理员，验证订单是否属于当前用户
        if (!isAdmin && !order.getUser().getId().equals(currentUser.getId())) {
            return ApiResponse.error(403, "无权查看此订单");
        }
        
        return ApiResponse.success(order);
    }

    @PostMapping
    public ApiResponse<Order> createOrder(@RequestBody List<Map<String, Object>> items) {
        try {
            // 从 SecurityContext 获取当前登录用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || authentication.getName() == null) {
                return ApiResponse.error(401, "未授权，请先登录");
            }
            
            String username = authentication.getName();
            User currentUser = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Order order = orderService.createOrder(currentUser.getId(), items);
            return ApiResponse.success("创建成功", order);
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(500, "订单创建失败：" + e.getMessage());
        }
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<Order> payOrder(@PathVariable Long id) {
        // 验证订单是否属于当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return ApiResponse.error(401, "未授权，请先登录");
        }
        
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Order order = orderService.getOrderById(id);
        
        // 验证订单是否属于当前用户
        if (!order.getUser().getId().equals(currentUser.getId())) {
            return ApiResponse.error(403, "无权操作此订单");
        }
        
        // 验证订单状态
        if (order.getStatus() != Order.Status.PENDING) {
            return ApiResponse.error(400, "只能支付待付款的订单");
        }
        
        return ApiResponse.success("付款成功", orderService.payOrder(id));
    }

    @PostMapping("/{id}/receive")
    public ApiResponse<Order> receiveOrder(@PathVariable Long id) {
        // 验证订单是否属于当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return ApiResponse.error(401, "未授权，请先登录");
        }
        
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Order order = orderService.getOrderById(id);
        
        // 验证订单是否属于当前用户
        if (!order.getUser().getId().equals(currentUser.getId())) {
            return ApiResponse.error(403, "无权操作此订单");
        }
        
        // 验证订单状态
        if (order.getStatus() != Order.Status.SHIPPED) {
            return ApiResponse.error(400, "只能签收已发货的订单");
        }
        
        return ApiResponse.success("签收成功", orderService.receiveOrder(id));
    }

    @PatchMapping("/{id}/status")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        Order.Status statusEnum = Order.Status.valueOf(status.toUpperCase());
        return ApiResponse.success("更新成功", orderService.updateOrderStatus(id, statusEnum));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancelOrder(@PathVariable Long id) {
        // 验证订单是否属于当前用户（普通用户只能取消自己的订单）
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getName() != null) {
            String username = authentication.getName();
            User currentUser = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Order order = orderService.getOrderById(id);
            
            // 如果不是管理员，验证订单是否属于当前用户
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            
            if (!isAdmin && !order.getUser().getId().equals(currentUser.getId())) {
                return ApiResponse.error(403, "无权操作此订单");
            }
        }
        
        orderService.cancelOrder(id);
        return ApiResponse.success("取消成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ApiResponse.success("删除成功", null);
    }
}

