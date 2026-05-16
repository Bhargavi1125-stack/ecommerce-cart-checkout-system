package com.ecommerce.cart_checkout.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.ecommerce.cart_checkout.dto.CheckoutRequest;
import com.ecommerce.cart_checkout.dto.OrderResponse;
import com.ecommerce.cart_checkout.entity.Cart;
import com.ecommerce.cart_checkout.entity.CartItem;
import com.ecommerce.cart_checkout.entity.Coupon;
import com.ecommerce.cart_checkout.entity.DiscountType;
import com.ecommerce.cart_checkout.entity.OrderItem;
import com.ecommerce.cart_checkout.entity.OrderStatus;
import com.ecommerce.cart_checkout.entity.Orders;
import com.ecommerce.cart_checkout.entity.Product;
import com.ecommerce.cart_checkout.exception.InsufficientStockException;
import com.ecommerce.cart_checkout.exception.PaymentFailedException;
import com.ecommerce.cart_checkout.exception.ResourceNotFoundException;
import com.ecommerce.cart_checkout.repository.CartRepository;
import com.ecommerce.cart_checkout.repository.CouponRepository;
import com.ecommerce.cart_checkout.repository.OrderItemRepository;
import com.ecommerce.cart_checkout.repository.OrdersRepository;
import com.ecommerce.cart_checkout.repository.ProductRepository;
import com.ecommerce.cart_checkout.service.CheckoutService;

import jakarta.transaction.Transactional;

@Service
public class CheckoutServiceImpl implements CheckoutService {

    private final CartRepository cartRepository;
    private final OrdersRepository ordersRepository;
    private final OrderItemRepository orderItemRepository;
    private final CouponRepository couponRepository;
    private final ProductRepository productRepository;

    public CheckoutServiceImpl(
            CartRepository cartRepository,
            OrdersRepository ordersRepository,
            OrderItemRepository orderItemRepository,
            CouponRepository couponRepository,
            ProductRepository productRepository
    ) {
        this.cartRepository = cartRepository;
        this.ordersRepository = ordersRepository;
        this.orderItemRepository = orderItemRepository;
        this.couponRepository = couponRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public OrderResponse checkout(CheckoutRequest request) {

        Cart cart = cartRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        if (cart.getCartItems().isEmpty()) {
            throw new ResourceNotFoundException("Cart is empty");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem item : cart.getCartItems()) {

            Product product = item.getProduct();

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            totalAmount = totalAmount.add(itemTotal);
        }

        
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {

            Coupon coupon = couponRepository.findByCode(request.getCouponCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

            if (coupon.getExpiryDate().isBefore(LocalDate.now())) {
                throw new RuntimeException("Coupon expired");
            }

            if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {

                BigDecimal discount = totalAmount.multiply(
                        coupon.getDiscountValue().divide(BigDecimal.valueOf(100))
                );

                totalAmount = totalAmount.subtract(discount);

            } else {
                totalAmount = totalAmount.subtract(coupon.getDiscountValue());
            }

            if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
                totalAmount = BigDecimal.ZERO;
            }
        }

       
        boolean paymentSuccess = true;

        if (!paymentSuccess) {
            throw new PaymentFailedException("Payment failed");
        }

      
        Orders order = new Orders();
        order.setUser(cart.getUser());
        order.setStatus(OrderStatus.SUCCESS);
        order.setTotalAmount(totalAmount);
        order.setCreatedAt(LocalDateTime.now());

        Orders savedOrder = ordersRepository.save(order);

       
        for (CartItem item : cart.getCartItems()) {

            Product product = item.getProduct();

            product.setStockQuantity(
                    product.getStockQuantity() - item.getQuantity()
            );
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(product);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItems.add(orderItem);
        }

        orderItemRepository.saveAll(orderItems);

        savedOrder.setOrderItems(orderItems);

      
        cart.getCartItems().clear();
        cartRepository.save(cart);

       
        OrderResponse response = new OrderResponse();
        response.setOrderId(savedOrder.getId());
        response.setStatus(savedOrder.getStatus());
        response.setTotalAmount(savedOrder.getTotalAmount());
        response.setMessage("Order placed successfully");

        return response;
    }

    @Override
    public Page<Orders> getOrderHistory(Long userId, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ordersRepository.findByUserId(userId, pageable);
    }
}


