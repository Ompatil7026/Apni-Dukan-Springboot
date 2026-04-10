// Updated PaymentService.java
package com.store.Apni_Dukan.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.SignatureException;

@Service
public class PaymentService {
    @Value("${razorpay.key}")
    private String razorpayKey;

    @Value("${razorpay.secret}")
    private String razorpaySecret;

    public String createRazorpayOrder(int amount, String currency) throws Exception {
        RazorpayClient client = new RazorpayClient(razorpayKey, razorpaySecret);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount);           // amount in paise
        orderRequest.put("currency", currency);
        orderRequest.put("payment_capture", 1);

        Order order = client.orders.create(orderRequest);
        return order.toString(); // Return full JSON string
    }

    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature) {
        try {
            // Create signature verification string
            String generatedSignature = hmacSha256(orderId + "|" + paymentId, razorpaySecret);
            return generatedSignature.equals(signature);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String hmacSha256(String data, String key) throws SignatureException {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hashBytes = mac.doFinal(data.getBytes());

            // Convert to hex string
            StringBuilder result = new StringBuilder();
            for (byte b : hashBytes) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        } catch (Exception e) {
            throw new SignatureException("Failed to generate HMAC signature: " + e.getMessage());
        }
    }
}
