package com.store.Apni_Dukan.controller;

import com.store.Apni_Dukan.entity.Order;
import com.store.Apni_Dukan.entity.Product;
import com.store.Apni_Dukan.service.OrderService;
import com.store.Apni_Dukan.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private ProductService productService;
    @Autowired
    private OrderService orderService;

    @GetMapping("/products")
    public List<Product> getAllProducts() { return productService.getAll(); }

//    @GetMapping("/orders")
//    public List<Order> getAllOrders() { return orderService.getAll(); }
}

