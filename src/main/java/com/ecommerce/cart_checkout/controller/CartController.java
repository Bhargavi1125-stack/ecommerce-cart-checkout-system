package com.ecommerce.cart_checkout.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.cart_checkout.dto.AddToCartRequest;
import com.ecommerce.cart_checkout.dto.CartResponse;
import com.ecommerce.cart_checkout.dto.UpdateCartRequest;
import com.ecommerce.cart_checkout.service.CartService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    @Operation(summary = "Add product to cart")
    @PostMapping("/add")
    @ResponseStatus(code = HttpStatus.CREATED)
    public CartResponse addToCart(@Valid @RequestBody AddToCartRequest request) {
        return cartService.addToCart(request);
    }
    @Operation(summary = "Get product to cart")
    @GetMapping("/{userId}")
    public CartResponse viewCart(@PathVariable Long userId) {
        return cartService.viewCart(userId);
    }
    @Operation(summary = "Update product to cart")
    @PutMapping("/update")
    public CartResponse updateCart(@Valid @RequestBody UpdateCartRequest request) {
        return cartService.updateCart(request);
    }
    @Operation(summary = "Delete product")
    @DeleteMapping("/remove/{cartItemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCartItem(@PathVariable Long cartItemId) {
        cartService.removeCartItem(cartItemId);
    }
}