package com.ecommerce.cart_checkout.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequest {

    private Long userId;

    private String couponCode;
}
