package com.ecommerce.cart_checkout.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.cart_checkout.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
