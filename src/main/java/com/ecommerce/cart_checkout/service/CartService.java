package com.ecommerce.cart_checkout.service;

import com.ecommerce.cart_checkout.dto.AddToCartRequest;
import com.ecommerce.cart_checkout.dto.CartResponse;
import com.ecommerce.cart_checkout.dto.UpdateCartRequest;

public interface CartService {
	 CartResponse addToCart(AddToCartRequest request);

	    CartResponse viewCart(Long userId);

	    CartResponse updateCart(UpdateCartRequest request);

	    void removeCartItem(Long cartItemId);
	}


