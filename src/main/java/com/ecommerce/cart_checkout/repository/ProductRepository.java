package com.ecommerce.cart_checkout.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.cart_checkout.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

}
