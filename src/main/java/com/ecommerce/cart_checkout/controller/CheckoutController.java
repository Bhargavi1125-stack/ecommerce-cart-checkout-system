package com.ecommerce.cart_checkout.controller;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.cart_checkout.dto.CheckoutRequest;
import com.ecommerce.cart_checkout.dto.OrderResponse;
import com.ecommerce.cart_checkout.entity.Orders;
import com.ecommerce.cart_checkout.service.CheckoutService;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public OrderResponse checkout(
            @RequestBody CheckoutRequest request
    ) {
        return checkoutService.checkout(request);
    }
    
    @GetMapping("/orders/{userId}")
    public Page<Orders> getOrderHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return checkoutService.getOrderHistory(userId, page, size);
    }
}