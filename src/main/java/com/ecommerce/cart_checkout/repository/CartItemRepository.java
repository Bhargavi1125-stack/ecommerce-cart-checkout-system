package com.ecommerce.cart_checkout.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.cart_checkout.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
