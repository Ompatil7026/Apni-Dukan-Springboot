// OrderService.java - Service to handle order operations
package com.store.Apni_Dukan.service;

import com.store.Apni_Dukan.entity.Order;
import com.store.Apni_Dukan.entity.CartItem;
import com.store.Apni_Dukan.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    public Order createOrderFromCart(String username, List<Map<String, Object>> cartItems, BigDecimal totalAmount) {
        Order order = new Order();
        order.setUsername(username);
        order.setTotalAmount(totalAmount);
        order.setStatus("PLACED");

        // Convert cart items to CartItem entities
        List<CartItem> orderItems = new ArrayList<>();
        for (Map<String, Object> item : cartItems) {
            CartItem cartItem = new CartItem();
            cartItem.setProductId(Long.valueOf(item.get("id").toString()));
            cartItem.setProductName(item.get("name").toString());
            cartItem.setQuantity(Integer.valueOf(item.get("quantity").toString()));

            // Handle price from discount_price or regular price
            Object discountPrice = item.get("discount_price");
            Object regularPrice = item.get("price");
            BigDecimal price = discountPrice != null ?
                    new BigDecimal(discountPrice.toString()) :
                    new BigDecimal(regularPrice.toString());
            cartItem.setPrice(price);

            orderItems.add(cartItem);
        }

        order.setItems(orderItems);
        return orderRepository.save(order);
    }

    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(status);
            return orderRepository.save(order);
        }
        return null;
    }

    public List<Order> getOrdersByUsername(String username) {
        return orderRepository.findByUsername(username);
    }

    public Order placeOrder(Order order) {
        order.setStatus("PLACED"); // or any default
        order.setCreatedAt(new java.util.Date());
        return orderRepository.save(order);
    }

}