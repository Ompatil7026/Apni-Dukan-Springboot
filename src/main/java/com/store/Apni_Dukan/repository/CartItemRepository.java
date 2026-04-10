package com.store.Apni_Dukan.repository;

import com.store.Apni_Dukan.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {}
