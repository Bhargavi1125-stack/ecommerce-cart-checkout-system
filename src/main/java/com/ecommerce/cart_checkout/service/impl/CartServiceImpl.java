package com.ecommerce.cart_checkout.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.cart_checkout.dto.AddToCartRequest;
import com.ecommerce.cart_checkout.dto.CartItemResponse;
import com.ecommerce.cart_checkout.dto.CartResponse;
import com.ecommerce.cart_checkout.dto.UpdateCartRequest;
import com.ecommerce.cart_checkout.entity.Cart;
import com.ecommerce.cart_checkout.entity.CartItem;
import com.ecommerce.cart_checkout.entity.Product;
import com.ecommerce.cart_checkout.entity.User;
import com.ecommerce.cart_checkout.exception.ResourceNotFoundException;
import com.ecommerce.cart_checkout.repository.CartItemRepository;
import com.ecommerce.cart_checkout.repository.CartRepository;
import com.ecommerce.cart_checkout.repository.ProductRepository;
import com.ecommerce.cart_checkout.repository.UserRepository;
import com.ecommerce.cart_checkout.service.CartService;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CartItemRepository cartItemRepository
    ) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
    }
    @Override
    public CartResponse addToCart(AddToCartRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });
        CartItem existingItem = null;

        for (CartItem item : cart.getCartItems()) {

            if (item.getProduct().getId()
                    .equals(product.getId())) {

                existingItem = item;
                break;
            }
        }

        if (existingItem != null) {

            
            existingItem.setQuantity(
                    existingItem.getQuantity()
                            + request.getQuantity()
            );

            cartItemRepository.save(existingItem);
        } else {

            
            CartItem cartItem = new CartItem();

            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());

            cartItemRepository.save(cartItem);
            cart.getCartItems().add(cartItem);
        }

        cartRepository.save(cart);

        return viewCart(user.getId());
    }

    @Override
    public CartResponse viewCart(Long userId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        List<CartItemResponse> itemResponses = new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.getCartItems()) {

            BigDecimal itemTotal = item.getProduct()
                    .getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(itemTotal);

            itemResponses.add(
                    new CartItemResponse(
                            item.getProduct().getId(),
                            item.getProduct().getName(),
                            item.getQuantity(),
                            item.getProduct().getPrice(),
                            itemTotal
                    )
            );
        }
        CartResponse response = new CartResponse();
        response.setCartId(cart.getId());
        response.setUserId(userId);
        response.setItems(itemResponses);
        response.setTotalAmount(total);

        return response;
    }
    @Override
    public CartResponse updateCart(UpdateCartRequest request) {

        CartItem cartItem = cartItemRepository.findById(request.getCartItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        cartItem.setQuantity(request.getQuantity());

        cartItemRepository.save(cartItem);

        return viewCart(cartItem.getCart().getUser().getId());
    }

    @Override
    public void removeCartItem(Long cartItemId) {

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        cartItemRepository.delete(cartItem);
    }
}