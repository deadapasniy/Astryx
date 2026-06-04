package com.example.astryx.controller;

import com.example.astryx.entity.Order;
import com.example.astryx.entity.PcBuild;
import com.example.astryx.entity.User;
import com.example.astryx.repository.OrderRepository;
import com.example.astryx.repository.PcBuildRepository;
import com.example.astryx.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
@Tag(name = "Orders", description = "Управління замовленнями")
public class OrderController {

    private final OrderRepository orderRepository;
    private final PcBuildRepository pcBuildRepository;
    private final UserRepository userRepository;

    public OrderController(OrderRepository orderRepository,
                           PcBuildRepository pcBuildRepository,
                           UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.pcBuildRepository = pcBuildRepository;
        this.userRepository = userRepository;
    }

    @Operation(summary = "Створити замовлення на основі збірки")
    @ApiResponse(responseCode = "200", description = "Замовлення створено")
    @ApiResponse(responseCode = "400", description = "Невалідні дані або порожня збірка")
    @ApiResponse(responseCode = "401", description = "Потрібна авторизація")
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> body, Authentication auth) {
        User user = resolveUser(auth);
        if (user == null) return ResponseEntity.status(401).body("Потрібна авторизація");

        Long buildId = Long.valueOf(body.get("buildId").toString());
        String address = (String) body.get("deliveryAddress");
        String phone   = (String) body.get("customerPhone");

        if (address == null || address.isBlank() || phone == null || phone.isBlank()) {
            return ResponseEntity.badRequest().body("Вкажіть адресу та телефон");
        }

        PcBuild build = pcBuildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.badRequest().body("Збірку не знайдено");
        if (build.getComponents().isEmpty()) return ResponseEntity.badRequest().body("Збірка порожня");

        Order order = new Order();
        order.setUser(user);
        order.setBuild(build);
        order.setTotalAmount(build.getTotalPrice());
        order.setDeliveryAddress(address.trim());
        order.setCustomerPhone(phone.trim());
        orderRepository.save(order);

        log.info("Order created id={} by user={}", order.getId(), user.getEmail());
        return ResponseEntity.ok(orderDto(order));
    }

    @GetMapping("/my")
    @Transactional(readOnly = true)
    public ResponseEntity<?> myOrders(Authentication auth) {
        User user = resolveUser(auth);
        if (user == null) return ResponseEntity.status(401).body("Потрібна авторизація");

        List<Map<String, Object>> orders = orderRepository
            .findByUserOrderByOrderDateDesc(user)
            .stream()
            .map(this::orderDto)
            .collect(Collectors.toList());

        return ResponseEntity.ok(orders);
    }

    @Operation(summary = "Скасувати замовлення зі статусом PENDING")
    @ApiResponse(responseCode = "200", description = "Замовлення скасовано")
    @ApiResponse(responseCode = "403", description = "Немає прав")
    @ApiResponse(responseCode = "404", description = "Замовлення не знайдено")
    @PatchMapping("/{id}/cancel")
    @Transactional
    public ResponseEntity<?> cancelOrder(@PathVariable Long id, Authentication auth) {
        User user = resolveUser(auth);
        if (user == null) return ResponseEntity.status(401).body("Потрібна авторизація");

        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) return ResponseEntity.notFound().build();
        if (!order.getUser().getId().equals(user.getId())) return ResponseEntity.status(403).body("Доступ заборонено");
        if (!"PENDING".equals(order.getStatus())) return ResponseEntity.badRequest().body("Скасувати можна лише замовлення зі статусом 'В обробці'");

        order.setStatus("CANCELLED");
        orderRepository.save(order);
        log.info("Order id={} cancelled by user={}", id, user.getEmail());
        return ResponseEntity.ok(orderDto(order));
    }

    private User resolveUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        return userRepository.findByEmail(auth.getName()).orElse(null);
    }

    private Map<String, Object> orderDto(Order o) {
        List<Map<String, Object>> comps = new ArrayList<>();
        if (o.getBuild() != null && o.getBuild().getComponents() != null) {
            o.getBuild().getComponents().forEach(c -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", c.getId());
                m.put("name", c.getName());
                m.put("category", c.getCategory());
                m.put("price", c.getPrice());
                comps.add(m);
            });
        }

        Map<String, Object> dto = new HashMap<>();
        dto.put("id",              o.getId());
        dto.put("totalAmount",     o.getTotalAmount());
        dto.put("status",          o.getStatus());
        dto.put("deliveryAddress", o.getDeliveryAddress() != null ? o.getDeliveryAddress() : "");
        dto.put("customerPhone",   o.getCustomerPhone()   != null ? o.getCustomerPhone()   : "");
        dto.put("orderDate",       o.getOrderDate() != null ? o.getOrderDate().toString() : "");
        dto.put("components",      comps);
        return dto;
    }
}
