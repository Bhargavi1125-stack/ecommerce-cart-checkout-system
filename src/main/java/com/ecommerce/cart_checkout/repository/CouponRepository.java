package com.ecommerce.cart_checkout.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import com.ecommerce.cart_checkout.entity.Coupon;

public interface CouponRepository extends JpaRepository<Coupon, String> {
	Optional<Coupon> findByCode(String code);

}
