// PaymentController.java
package com.store.Apni_Dukan.controller;

import com.store.Apni_Dukan.service.PaymentService;
import com.store.Apni_Dukan.service.OrderService;
import com.store.Apni_Dukan.entity.Order;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:5173")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> orderRequest) {
        System.out.println("🔔 Received create-order request: " + orderRequest);
        try {
            int amount = (Integer) orderRequest.get("amount");
            String currency = (String) orderRequest.get("currency");

            String orderStr = paymentService.createRazorpayOrder(amount, currency);
            JSONObject orderJson = new JSONObject(orderStr);

            return ResponseEntity.ok(orderJson.toMap());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, Object> verifyRequest) {
        try {
            String orderId = (String) verifyRequest.get("razorpay_order_id");
            String paymentId = (String) verifyRequest.get("razorpay_payment_id");
            String signature = (String) verifyRequest.get("razorpay_signature");
            List<Map<String, Object>> cartItems = (List<Map<String, Object>>) verifyRequest.get("cartItems");

            boolean isValid = paymentService.verifyPaymentSignature(orderId, paymentId, signature);

            if (isValid) {
                // Calculate total amount from cart items
                BigDecimal totalAmount = BigDecimal.ZERO;
                for (Map<String, Object> item : cartItems) {
                    int quantity = Integer.valueOf(item.get("quantity").toString());
                    Object discountPrice = item.get("discount_price");
                    Object regularPrice = item.get("price");
                    BigDecimal price = discountPrice != null ?
                            new BigDecimal(discountPrice.toString()) :
                            new BigDecimal(regularPrice.toString());
                    totalAmount = totalAmount.add(price.multiply(BigDecimal.valueOf(quantity)));
                }

                // Create order in database
                // You can get username from JWT token or session
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                String username = auth.getName();
                Order savedOrder = orderService.createOrderFromCart(username, cartItems, totalAmount);

                // Update order status to PAID
                orderService.updateOrderStatus(savedOrder.getId(), "PAID");

                return ResponseEntity.ok().body(Map.of(
                        "status", "success",
                        "message", "Payment verified and order created successfully",
                        "orderId", savedOrder.getId()
                ));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "failed", "message", "Payment verification failed"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Error verifying payment: " + e.getMessage()));
        }
    }

    @GetMapping("/orders/{username}")
    public ResponseEntity<?> getOrderHistory(@PathVariable String username) {
        try {
            List<Order> orders = orderService.getOrdersByUsername(username);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching orders: " + e.getMessage());
        }
    }


}