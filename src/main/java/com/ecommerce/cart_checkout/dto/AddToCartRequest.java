package com.ecommerce.cart_checkout.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddToCartRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long productId;

    @Positive
    private Integer quantity;
}
