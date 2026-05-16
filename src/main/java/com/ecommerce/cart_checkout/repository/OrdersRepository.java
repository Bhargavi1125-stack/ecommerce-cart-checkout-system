package com.ecommerce.cart_checkout.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.cart_checkout.entity.Orders;

public interface OrdersRepository extends JpaRepository<Orders, Long> {

    Page<Orders> findByUserId(Long userId, Pageable pageable);
}