package com.ecommerce.cart_checkout.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.cart_checkout.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
