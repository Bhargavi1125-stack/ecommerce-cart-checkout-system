package com.ecommerce.cart_checkout.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCartRequest {

    @NotNull
    private Long cartItemId;

    @Positive
    private Integer quantity;
}