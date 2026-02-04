package com.example.ecom.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "carts")
@ToString(exclude = {"cartItems"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long cartId;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "cart", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE}, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();

    // ← Garder temporairement si vous voulez faire une migration plus tard, mais ce n'est pas nécessaire
    // private Double totalPrice;

    @Transient
    public double getTotalPrice() {   // ← Renommer en getTotalPrice() pour que cela fonctionne automatiquement avec MapStruct + JSON
        if (cartItems == null) {
            return 0.0;
        }
        return cartItems.stream()
                .mapToDouble(item -> item.getProductPrice() * item.getQuantity())
                .sum();
    }
}
