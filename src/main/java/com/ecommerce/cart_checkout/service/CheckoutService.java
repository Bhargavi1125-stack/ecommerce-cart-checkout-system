package com.ecommerce.cart_checkout.service;

import org.springframework.data.domain.Page;

import com.ecommerce.cart_checkout.dto.CheckoutRequest;
import com.ecommerce.cart_checkout.dto.OrderResponse;
import com.ecommerce.cart_checkout.entity.Orders;

public interface CheckoutService {
	 OrderResponse checkout(CheckoutRequest request);

	    Page<Orders> getOrderHistory(Long userId, int page, int size);
	}


