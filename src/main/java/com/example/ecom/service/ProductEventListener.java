package com.example.ecom.service;

import com.example.ecom.event.ProductUpdatedEvent;
import com.example.ecom.model.Cart;
import com.example.ecom.repositories.CartRepository;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductEventListener {

    private final CartRepository cartRepository;
    private final CartService cartService;

    public ProductEventListener(CartRepository cartRepository,
                                CartService cartService) {
        this.cartRepository = cartRepository;
        this.cartService = cartService;
    }

    @Async
    @EventListener
    public void handleProductUpdated(ProductUpdatedEvent event) {
        List<Cart> carts =
                cartRepository.findCartsByProductID(event.productId());

        carts.forEach(cart ->
                cartService.updateProductInCarts(
                        cart.getCartId(), event.productId()));
    }
}
