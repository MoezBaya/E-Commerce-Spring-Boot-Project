package com.example.ecom.service;

import com.example.ecom.exceptions.APIException;
import com.example.ecom.exceptions.ResourceNotFoundException;
import com.example.ecom.model.*;
import com.example.ecom.payload.OrderDTO;
import com.example.ecom.payload.OrderItemDTO;
import com.example.ecom.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final ModelMapper modelMapper;

    @Override
    public OrderDTO placeOrder(String emailId,
                               Long addressId,
                               String paymentMethod,
                               String pgName,
                               String pgPaymentId,
                               String pgStatus,
                               String pgResponseMessage) {

        // 1️⃣ Récupérer le panier
        Cart cart = cartRepository.findCartByEmail(emailId);
        if (cart == null || cart.getCartItems().isEmpty()) {
            throw new APIException("Cart is empty");
        }

        // 2️⃣ Récupérer l'adresse
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Address", "id", addressId));

        // 3️⃣ Créer la commande
        Order order = new Order();
        order.setEmail(emailId);
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(cart.getTotalPrice());
        order.setOrderStatus("ORDER_ACCEPTED");
        order.setAddress(address);

        Order savedOrder = orderRepository.save(order);

        // 4️⃣ Paiement
        Payment payment = new Payment(
                paymentMethod,
                pgPaymentId,
                pgStatus,
                pgResponseMessage,
                pgName
        );
        payment.setOrder(savedOrder);
        paymentRepository.save(payment);

        savedOrder.setPayment(payment);

        // 5️⃣ Convertir CartItems → OrderItems
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getCartItems()) {
            Product product = cartItem.getProduct();

            // Vérification du stock
            if (product.getQuantity() < cartItem.getQuantity()) {
                throw new APIException(
                        "Insufficient stock for product: " + product.getProductName()
                );
            }

            // Mettre à jour le stock
            product.setQuantity(product.getQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setDiscount(cartItem.getDiscount());
            orderItem.setOrderProductPrice(cartItem.getProductPrice());

            orderItems.add(orderItem);
        }

        orderItemRepository.saveAll(orderItems);

        // 6️⃣ Vider le panier (de manière propre)
        cartService.clearCart(cart.getCartId());

        // 7️⃣ Mapper vers DTO
        OrderDTO orderDTO = modelMapper.map(savedOrder, OrderDTO.class);
        orderDTO.setAddressId(addressId);
        orderDTO.setOrderItems(
                orderItems.stream()
                        .map(item -> modelMapper.map(item, OrderItemDTO.class))
                        .toList()
        );

        return orderDTO;
    }
}
