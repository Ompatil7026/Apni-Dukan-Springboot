package com.store.Apni_Dukan.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Entity
@Data
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private BigDecimal totalAmount;
    private String status; // e.g., "PLACED", "PAID"
    private Date createdAt = new Date();

    @OneToMany(cascade = CascadeType.ALL)
    private List<CartItem> items;

    // Constructors, getters, setters
}

