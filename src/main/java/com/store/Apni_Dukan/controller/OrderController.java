package com.store.Apni_Dukan.controller;

import com.store.Apni_Dukan.entity.Order;
import com.store.Apni_Dukan.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping
    public List<Order> getUserOrders(Authentication authentication) {
        return orderService.getOrdersByUsername(authentication.getName());
    }

    @PostMapping
    public Order placeOrder(@RequestBody Order order, Authentication authentication) {
        order.setUsername(authentication.getName());
        return orderService.placeOrder(order);
    }
}
