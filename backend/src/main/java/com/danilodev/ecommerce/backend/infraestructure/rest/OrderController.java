package com.danilodev.ecommerce.backend.infraestructure.rest;

import com.danilodev.ecommerce.backend.application.OrderService;
import com.danilodev.ecommerce.backend.domain.model.Order;
import com.danilodev.ecommerce.backend.domain.model.OrderState;
import com.danilodev.ecommerce.backend.domain.model.User;
import com.danilodev.ecommerce.backend.domain.model.UserType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orderService;
    private final CurrentUser currentUser;

    public OrderController(OrderService orderService, CurrentUser currentUser) {
        this.orderService = orderService;
        this.currentUser = currentUser;
    }

    @PostMapping
    public ResponseEntity<Order> save(@RequestBody Order order, Authentication authentication) {
        return ResponseEntity.ok(orderService.create(order, currentUser.get(authentication).getId()));
    }

    /** Solo ADMIN (ver SecurityConfig). */
    @PostMapping(value = "/update/state/order", consumes = "multipart/form-data")
    public ResponseEntity<String> updateStateById(@RequestParam Integer id, @RequestParam String state) {
        orderService.updateState(id, OrderState.valueOf(state));
        return ResponseEntity.ok("Estado actualizado correctamente");
    }

    /** ADMIN ve todos los pedidos; USER solo los suyos. */
    @GetMapping
    public ResponseEntity<Iterable<Order>> findAll(Authentication authentication) {
        User user = currentUser.get(authentication);
        return ResponseEntity.ok(user.getUserType() == UserType.ADMIN
                ? orderService.findAll() : orderService.findByUserId(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> findById(@PathVariable Integer id, Authentication authentication) {
        Order order = orderService.findById(id);
        currentUser.requireOwnerOrAdmin(authentication, order.getUserId());
        return ResponseEntity.ok(order);
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<Iterable<Order>> findByUser(@PathVariable Integer userId, Authentication authentication) {
        currentUser.requireOwnerOrAdmin(authentication, userId);
        return ResponseEntity.ok(orderService.findByUserId(userId));
    }
}
