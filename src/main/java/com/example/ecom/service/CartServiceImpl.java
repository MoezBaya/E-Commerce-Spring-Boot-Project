package com.example.ecom.service;

import com.example.ecom.exceptions.APIException;
import com.example.ecom.exceptions.ResourceNotFoundException;
import com.example.ecom.mapper.CartMapper;
import com.example.ecom.model.Cart;
import com.example.ecom.model.CartItem;
import com.example.ecom.model.Product;
import com.example.ecom.payload.CartDTO;
import com.example.ecom.repositories.CartItemRepository;
import com.example.ecom.repositories.CartRepository;
import com.example.ecom.repositories.ProductRepository;
import com.example.ecom.util.AuthUtil;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    private static final Logger log = LoggerFactory.getLogger(CartServiceImpl.class);

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final CartMapper cartMapper;
    private final AuthUtil authUtil;

    public CartServiceImpl(
            CartRepository cartRepository,
            ProductRepository productRepository,
            CartItemRepository cartItemRepository,
            CartMapper cartMapper,
            AuthUtil authUtil) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartMapper = cartMapper;
        this.authUtil = authUtil;
    }

    @Transactional
    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new APIException("Quantity must be greater than 0");
        }

        Cart cart = getOrCreateCart();
        Hibernate.initialize(cart.getCartItems());

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (cartItemRepository.findCartItemByProductIdAndCartId(cart.getCartId(), productId) != null) {
            throw new APIException("Product already in cart: " + product.getProductName());
        }

        if (product.getQuantity() < quantity) {
            throw new APIException("Only " + product.getQuantity() + " available for " + product.getProductName());
        }

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setProductPrice(product.getSpecialPrice());
        item.setDiscount(product.getDiscount());

        cart.getCartItems().add(item);
        cartItemRepository.save(item);

        return cartMapper.toDTO(cart);
    }

    @Override
    public List<CartDTO> getAllCarts() {
        List<Cart> carts = cartRepository.findAll();
        if (carts.isEmpty()) {
            throw new APIException("No carts found");
        }
        return carts.stream().map(cartMapper::toDTO).toList();
    }

    @Override
    public CartDTO getCart(String emailId, Long cartId) {
        Cart cart = cartRepository.findCartByEmailAndCartId(emailId, cartId);
        if (cart == null) {
            throw new ResourceNotFoundException("Cart", "id", cartId);
        }
        Hibernate.initialize(cart.getCartItems());
        return cartMapper.toDTO(cart);
    }

    @Transactional
    @Override
    public CartDTO updateProductQuantityInCart(Long productId, Integer delta) {
        String email = authUtil.loggedInEmail();
        Cart cart = cartRepository.findCartByEmail(email);
        if (cart == null) {
            throw new ResourceNotFoundException("Cart", "email", email);
        }

        CartItem item = cartItemRepository.findCartItemByProductIdAndCartId(cart.getCartId(), productId);
        if (item == null) {
            throw new APIException("Product not in cart");
        }

        int newQty = item.getQuantity() + delta;
        if (newQty < 0) {
            throw new APIException("Quantity cannot be negative");
        }

        Product product = item.getProduct();
        if (newQty > product.getQuantity()) {
            throw new APIException("Not enough stock");
        }

        if (newQty == 0) {
            cart.getCartItems().remove(item);
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(newQty);
            item.setProductPrice(product.getSpecialPrice());
            item.setDiscount(product.getDiscount());
            cartItemRepository.save(item);
        }

        cartRepository.save(cart);

        return cartMapper.toDTO(cart);
    }

    @Transactional
    @Override
    public CartDTO deleteProductFromCart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "id", cartId));

        CartItem item = cartItemRepository.findCartItemByProductIdAndCartId(cartId, productId);
        if (item == null) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }

        cart.getCartItems().remove(item);
        cartItemRepository.delete(item);

        cartRepository.save(cart);

        return cartMapper.toDTO(cart);
    }

    @Transactional
    @Override
    public void clearCart(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "id", cartId));

        cartItemRepository.deleteAll(cart.getCartItems());
        cart.getCartItems().clear();

        cartRepository.save(cart);
    }

    @Override
    public void updateProductInCarts(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "id", cartId));

        CartItem item = cartItemRepository.findCartItemByProductIdAndCartId(cartId, productId);
        if (item == null) {
            return;
        }

        Product product = productRepository.findById(productId).orElseThrow();
        item.setProductPrice(product.getSpecialPrice());
        item.setDiscount(product.getDiscount());

        cartItemRepository.save(item);
        cartRepository.save(cart);
    }

    // ────────────────────────────────────────────────
    //  Méthodes Utilitaires Privées
    // ────────────────────────────────────────────────

    private Cart getOrCreateCart() {
        String email = authUtil.loggedInEmail();
        Cart cart = cartRepository.findCartByEmail(email);

        if (cart != null) {
            Hibernate.initialize(cart.getCartItems());
            return cart;
        }

        Cart newCart = new Cart();
        newCart.setUser(authUtil.loggedInUser());
        return cartRepository.save(newCart);
    }
}