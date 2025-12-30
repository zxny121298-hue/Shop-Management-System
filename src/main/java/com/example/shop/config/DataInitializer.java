package com.example.shop.config;

import com.example.shop.entity.Order;
import com.example.shop.entity.Product;
import com.example.shop.entity.User;
import com.example.shop.repository.OrderRepository;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.UserRepository;
import com.example.shop.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeUsers();
        initializeProducts();
        initializeOrders();
    }

    private void initializeUsers() {
        // Initialize admin user
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@example.com")
                    .role(User.Role.ADMIN)
                    .status(User.Status.ACTIVE)
                    .build();
            userRepository.save(admin);
            log.info("✅ 管理员用户创建成功: admin / admin123");
        } else {
            // Update password if user already exists
            userRepository.findByUsername("admin").ifPresent(admin -> {
                admin.setPassword(passwordEncoder.encode("admin123"));
                userRepository.save(admin);
                log.info("✅ 管理员用户密码已更新: admin / admin123");
            });
        }

        // Initialize regular user
        if (userRepository.findByUsername("user").isEmpty()) {
            User user = User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .email("user@example.com")
                    .role(User.Role.USER)
                    .status(User.Status.ACTIVE)
                    .build();
            userRepository.save(user);
            log.info("✅ 普通用户创建成功: user / user123");
        } else {
            // Update password if user already exists
            userRepository.findByUsername("user").ifPresent(user -> {
                user.setPassword(passwordEncoder.encode("user123"));
                userRepository.save(user);
                log.info("✅ 普通用户密码已更新: user / user123");
            });
        }
    }

    private void initializeProducts() {
        if (productRepository.count() > 0) {
            log.info("商品数据已存在，跳过初始化");
            return;
        }

        List<Product> products = Arrays.asList(
                Product.builder()
                        .name("iPhone 15 Pro Max")
                        .price(new BigDecimal("9999.00"))
                        .stock(50)
                        .category("电子产品")
                        .description("苹果最新款旗舰手机，配备A17 Pro芯片，6.7英寸Super Retina XDR显示屏")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("MacBook Pro 16英寸")
                        .price(new BigDecimal("19999.00"))
                        .stock(30)
                        .category("电子产品")
                        .description("专业级笔记本电脑，M3 Max芯片，16英寸Liquid Retina XDR显示屏")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("AirPods Pro 2")
                        .price(new BigDecimal("1899.00"))
                        .stock(100)
                        .category("电子产品")
                        .description("主动降噪无线耳机，空间音频，MagSafe充电盒")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Nike Air Max 270")
                        .price(new BigDecimal("899.00"))
                        .stock(80)
                        .category("服装鞋帽")
                        .description("经典运动鞋，舒适透气，适合日常运动和休闲穿着")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Adidas Ultraboost 22")
                        .price(new BigDecimal("1299.00"))
                        .stock(60)
                        .category("服装鞋帽")
                        .description("高性能跑鞋，Boost中底技术，提供卓越缓震和能量回馈")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Sony WH-1000XM5 耳机")
                        .price(new BigDecimal("2999.00"))
                        .stock(40)
                        .category("电子产品")
                        .description("顶级降噪耳机，30小时续航，LDAC高解析度音频")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("iPad Air 11英寸")
                        .price(new BigDecimal("4799.00"))
                        .stock(70)
                        .category("电子产品")
                        .description("轻薄平板电脑，M2芯片，支持Apple Pencil和妙控键盘")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Dyson V15 Detect 吸尘器")
                        .price(new BigDecimal("5490.00"))
                        .stock(25)
                        .category("家用电器")
                        .description("无线吸尘器，激光探测技术，60分钟续航")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("小米13 Ultra")
                        .price(new BigDecimal("5999.00"))
                        .stock(90)
                        .category("电子产品")
                        .description("徕卡影像旗舰手机，1英寸大底传感器，专业摄影体验")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("爱英斯坦的大脑")
                        .price(new BigDecimal("0.10"))
                        .stock(50)
                        .category("其他")
                        .description("购买直接接入你的大脑")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("华为 MateBook X Pro")
                        .price(new BigDecimal("8999.00"))
                        .stock(35)
                        .category("电子产品")
                        .description("超轻薄笔记本，13.9英寸3K触控屏，11代酷睿处理器")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Canon EOS R6 Mark II")
                        .price(new BigDecimal("15999.00"))
                        .stock(15)
                        .category("电子产品")
                        .description("全画幅无反相机，2420万像素，4K视频录制")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Nintendo Switch OLED")
                        .price(new BigDecimal("2399.00"))
                        .stock(55)
                        .category("电子产品")
                        .description("游戏主机，7英寸OLED屏幕，支持TV模式和掌机模式")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Apple Watch Series 9")
                        .price(new BigDecimal("2999.00"))
                        .stock(65)
                        .category("电子产品")
                        .description("智能手表，S9芯片，健康监测，18小时续航")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Samsung 55寸 QLED电视")
                        .price(new BigDecimal("6999.00"))
                        .stock(20)
                        .category("家用电器")
                        .description("4K QLED智能电视，量子点技术，HDR10+支持")
                        .status(Product.Status.ACTIVE)
                        .build(),
                Product.builder()
                        .name("Bose SoundLink Revolve+")
                        .price(new BigDecimal("2299.00"))
                        .stock(45)
                        .category("电子产品")
                        .description("360度环绕音效蓝牙音箱，16小时续航，防水设计")
                        .status(Product.Status.ACTIVE)
                        .build()
        );

        productRepository.saveAll(products);
        log.info("✅ 成功初始化 {} 个商品", products.size());
    }

    /**
     * 初始化订单数据
     * 创建一些示例订单，包括不同状态的订单
     */
    private void initializeOrders() {
        if (orderRepository.count() > 0) {
            log.info("订单数据已存在，跳过初始化");
            return;
        }

        try {
            // 获取用户（确保用户已初始化）
            User admin = userRepository.findByUsername("admin")
                    .orElseThrow(() -> new RuntimeException("管理员用户不存在，请先初始化用户"));
            User user = userRepository.findByUsername("user")
                    .orElseThrow(() -> new RuntimeException("普通用户不存在，请先初始化用户"));

            // 获取商品（确保商品已初始化）
            List<Product> products = productRepository.findAll();
            if (products.isEmpty()) {
                log.warn("商品数据为空，跳过订单初始化");
                return;
            }

            // 订单1：普通用户的待付款订单（包含多个商品）
            if (products.size() >= 2) {
                List<Map<String, Object>> items1 = Arrays.asList(
                        createOrderItem(products.get(0).getId(), 2),
                        createOrderItem(products.get(1).getId(), 1)
                );
                Order order1 = orderService.createOrder(user.getId(), items1);
                log.info("✅ 创建订单1: 订单号={}, 用户={}, 状态={}, 金额={}",
                        order1.getOrderNo(), user.getUsername(), order1.getStatus(), order1.getTotalAmount());
            }

            // 订单2：普通用户的已付款订单
            if (products.size() >= 1) {
                List<Map<String, Object>> items2 = Arrays.asList(
                        createOrderItem(products.get(0).getId(), 1)
                );
                Order order2 = orderService.createOrder(user.getId(), items2);
                // 支付订单
                Order paidOrder2 = orderService.payOrder(order2.getId());
                log.info("✅ 创建订单2: 订单号={}, 用户={}, 状态={}, 金额={}",
                        paidOrder2.getOrderNo(), user.getUsername(), paidOrder2.getStatus(), paidOrder2.getTotalAmount());
            }

            // 订单3：普通用户的已发货订单
            if (products.size() >= 3) {
                List<Map<String, Object>> items3 = Arrays.asList(
                        createOrderItem(products.get(2).getId(), 1)
                );
                Order order3 = orderService.createOrder(user.getId(), items3);
                // 支付订单
                orderService.payOrder(order3.getId());
                // 发货（更新状态为已发货）
                Order shippedOrder3 = orderService.updateOrderStatus(order3.getId(), Order.Status.SHIPPED);
                log.info("✅ 创建订单3: 订单号={}, 用户={}, 状态={}, 金额={}",
                        shippedOrder3.getOrderNo(), user.getUsername(), shippedOrder3.getStatus(), shippedOrder3.getTotalAmount());
            }

            // 订单4：普通用户的已完成订单
            if (products.size() >= 4) {
                List<Map<String, Object>> items4 = Arrays.asList(
                        createOrderItem(products.get(3).getId(), 2)
                );
                Order order4 = orderService.createOrder(user.getId(), items4);
                // 支付订单
                orderService.payOrder(order4.getId());
                // 发货
                orderService.updateOrderStatus(order4.getId(), Order.Status.SHIPPED);
                // 签收（完成订单）
                Order completedOrder4 = orderService.receiveOrder(order4.getId());
                log.info("✅ 创建订单4: 订单号={}, 用户={}, 状态={}, 金额={}",
                        completedOrder4.getOrderNo(), user.getUsername(), completedOrder4.getStatus(), completedOrder4.getTotalAmount());
            }

            // 订单5：管理员的订单
            if (products.size() >= 2) {
                List<Map<String, Object>> items5 = Arrays.asList(
                        createOrderItem(products.get(1).getId(), 1),
                        createOrderItem(products.get(0).getId(), 1)
                );
                Order order5 = orderService.createOrder(admin.getId(), items5);
                // 支付订单
                Order paidOrder5 = orderService.payOrder(order5.getId());
                log.info("✅ 创建订单5: 订单号={}, 用户={}, 状态={}, 金额={}",
                        paidOrder5.getOrderNo(), admin.getUsername(), paidOrder5.getStatus(), paidOrder5.getTotalAmount());
            }

            log.info("✅ 成功初始化订单数据");
        } catch (Exception e) {
            log.error("❌ 订单初始化失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 创建订单项的辅助方法
     *
     * @param productId 商品ID
     * @param quantity 数量
     * @return 订单项 Map
     */
    private Map<String, Object> createOrderItem(Long productId, Integer quantity) {
        Map<String, Object> item = new HashMap<>();
        item.put("productId", productId);
        item.put("quantity", quantity);
        return item;
    }
}

