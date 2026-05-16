package com.ecommerce.cart_checkout.dto;

import java.math.BigDecimal;

import com.ecommerce.cart_checkout.entity.OrderStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderResponse {

    private Long orderId;

    private BigDecimal totalAmount;

    private OrderStatus status;

    private String message;
}