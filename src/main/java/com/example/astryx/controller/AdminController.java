package com.example.astryx.controller;

import com.example.astryx.dto.ComponentRequest;
import com.example.astryx.entity.Component;
import com.example.astryx.entity.Order;
import com.example.astryx.repository.ComponentRepository;
import com.example.astryx.repository.OrderRepository;
import com.example.astryx.repository.PcBuildRepository;
import com.example.astryx.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Адміністративні операції (лише ADMIN)")
public class AdminController {

    private final ComponentRepository componentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final PcBuildRepository pcBuildRepository;

    public AdminController(ComponentRepository componentRepository,
                           OrderRepository orderRepository,
                           UserRepository userRepository,
                           PcBuildRepository pcBuildRepository) {
        this.componentRepository = componentRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.pcBuildRepository = pcBuildRepository;
    }

    /* ── STATS ── */
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        long components = componentRepository.count();
        long users      = userRepository.count();
        long orders     = orderRepository.count();
        BigDecimal revenue = orderRepository.findAll().stream()
            .filter(o -> !"CANCELLED".equals(o.getStatus()))
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
            "components", components,
            "users",      users,
            "orders",     orders,
            "revenue",    revenue
        );
    }

    /* ── COMPONENTS CRUD ── */
    @GetMapping("/components")
    public List<Component> allComponents() {
        return componentRepository.findAll();
    }

    @Operation(summary = "Створити новий компонент")
    @ApiResponse(responseCode = "200", description = "Компонент створено")
    @ApiResponse(responseCode = "400", description = "Невалідні дані")
    @PostMapping("/components")
    public ResponseEntity<?> createComponent(@Valid @RequestBody ComponentRequest body) {
        if (isBlank(body.getName()) || isBlank(body.getCategory()) || isBlank(body.getBrand())) {
            return ResponseEntity.badRequest().body("Назва, категорія та бренд обов'язкові");
        }
        if (body.getPrice() == null || body.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Вкажіть коректну ціну");
        }

        Component component = new Component();
        component.setName(body.getName().trim());
        component.setCategory(body.getCategory().trim());
        component.setBrand(body.getBrand().trim());
        component.setPrice(body.getPrice());
        component.setStockQuantity(body.getStockQuantity() != null ? body.getStockQuantity() : 0);
        component.setSocketType(body.getSocketType());
        component.setRamType(body.getRamType());
        component.setPowerConsumptionW(body.getPowerConsumptionW());
        component.setPowerCapacityW(body.getPowerCapacityW());
        component.setImageUrl(body.getImageUrl());
        component.setDescription(body.getDescription());

        Component saved = componentRepository.save(component);
        log.info("Admin created component id={} name={}", saved.getId(), saved.getName());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/components/{id}")
    public ResponseEntity<?> updateComponent(@PathVariable Long id, @RequestBody Component body) {
        Component existing = componentRepository.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();

        if (!isBlank(body.getName()))     existing.setName(body.getName());
        if (!isBlank(body.getCategory())) existing.setCategory(body.getCategory());
        if (!isBlank(body.getBrand()))    existing.setBrand(body.getBrand());
        if (body.getPrice() != null)      existing.setPrice(body.getPrice());
        if (body.getStockQuantity() != null) existing.setStockQuantity(body.getStockQuantity());
        if (body.getSocketType() != null) existing.setSocketType(body.getSocketType());
        if (body.getRamType() != null)    existing.setRamType(body.getRamType());
        if (body.getPowerConsumptionW() != null) existing.setPowerConsumptionW(body.getPowerConsumptionW());
        if (body.getPowerCapacityW() != null)    existing.setPowerCapacityW(body.getPowerCapacityW());
        if (body.getImageUrl() != null)   existing.setImageUrl(body.getImageUrl());
        if (body.getDescription() != null) existing.setDescription(body.getDescription());

        return ResponseEntity.ok(componentRepository.save(existing));
    }

    @DeleteMapping("/components/{id}")
    @Transactional
    public ResponseEntity<?> deleteComponent(@PathVariable Long id) {
        if (!componentRepository.existsById(id)) return ResponseEntity.notFound().build();
        pcBuildRepository.findAll().forEach(build -> {
            build.getComponents().removeIf(c -> c.getId().equals(id));
            pcBuildRepository.save(build);
        });
        componentRepository.deleteById(id);
        log.info("Admin deleted component id={}", id);
        return ResponseEntity.ok(Map.of("deleted", id));
    }

    /* ── ORDERS ── */
    @Operation(summary = "Список усіх замовлень")
    @GetMapping("/orders")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> allOrders() {
        return orderRepository.findAll().stream()
            .map(this::orderDto)
            .collect(Collectors.toList());
    }

    @DeleteMapping("/orders/{id}")
    @Transactional
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) return ResponseEntity.notFound().build();
        if (!"CANCELLED".equals(order.getStatus())) {
            return ResponseEntity.badRequest().body("Можна видаляти лише скасовані замовлення");
        }
        orderRepository.deleteById(id);
        log.info("Admin deleted order id={}", id);
        return ResponseEntity.ok(Map.of("deleted", id));
    }

    @PatchMapping("/orders/{id}/status")
    @Transactional
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id,
                                               @RequestBody Map<String, String> body) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) return ResponseEntity.notFound().build();

        String newStatus = body.get("status");
        List<String> allowed = List.of("PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");
        if (!allowed.contains(newStatus)) {
            return ResponseEntity.badRequest().body("Неприпустимий статус");
        }
        order.setStatus(newStatus);
        return ResponseEntity.ok(orderDto(orderRepository.save(order)));
    }

    /* ── USERS ── */
    @GetMapping("/users")
    public List<Map<String, Object>> allUsers() {
        return userRepository.findAll().stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("email", u.getEmail());
            m.put("firstName", u.getFirstName());
            m.put("lastName", u.getLastName() != null ? u.getLastName() : "");
            m.put("role", u.getRole());
            m.put("createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : "");
            return m;
        }).collect(Collectors.toList());
    }

    /* ── helpers ── */
    private Map<String, Object> orderDto(Order o) {
        List<Map<String, Object>> comps = new ArrayList<>();
        if (o.getBuild() != null && o.getBuild().getComponents() != null) {
            o.getBuild().getComponents().forEach(c -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id",       c.getId());
                m.put("name",     c.getName());
                m.put("category", c.getCategory());
                m.put("price",    c.getPrice());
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
        if (o.getUser() != null) {
            dto.put("userEmail",   o.getUser().getEmail());
            dto.put("userName",    o.getUser().getFirstName() + " " + o.getUser().getLastName());
        }
        return dto;
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}
