package com.example.ecom.mapper;

import com.example.ecom.model.Cart;
import com.example.ecom.model.CartItem;
import com.example.ecom.payload.CartDTO;
import com.example.ecom.payload.ProductDTO;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CartMapper {

    @Mapping(source = "cartItems", target = "products")
    @Mapping(target = "totalPrice", expression = "java(cart.getTotalPrice())")  // ← Ici est la solution
    CartDTO toDTO(Cart cart);


        // ────────────────────────────────────────────────
        //  Mapping de CartItem → ProductDTO
        // ────────────────────────────────────────────────
        @Mapping(target = "productId",     source = "product.productId")
        @Mapping(target = "productName",   source = "product.productName")
        @Mapping(target = "image",         source = "product.image")
        @Mapping(target = "description",   source = "product.description")
        @Mapping(target = "price",         source = "product.price")
        @Mapping(target = "discount",      source = "product.discount")
        @Mapping(target = "specialPrice",  source = "product.specialPrice")
        @Mapping(target = "quantity",      source = "quantity")          // Directement de CartItem
        ProductDTO toProductDTO(CartItem cartItem);

    List<ProductDTO> toProductDTOs(List<CartItem> items);
}
