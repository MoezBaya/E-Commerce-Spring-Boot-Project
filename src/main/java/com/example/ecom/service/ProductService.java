package com.example.ecom.service;

import com.example.ecom.payload.ProductDTO;
import com.example.ecom.payload.ProductResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {

    /**
     * Récupérer tous les produits avec pagination et tri
     */
    ProductResponse getAllProducts(Pageable pageable);

    /**
     * Ajouter un produit dans une catégorie donnée
     */
    ProductDTO saveProduct(Long categoryId, ProductDTO productDTO);

    /**
     * Récupérer tous les produits d'une catégorie avec pagination et tri
     */
    ProductResponse getProductsByCategory(Long categoryId, Pageable pageable);

    /**
     * Rechercher les produits par mot clé avec pagination et tri
     */
    ProductResponse searchProducts(String keyword, Pageable pageable);

    /**
     * Mettre à jour un produit existant
     */
    ProductDTO updateProduct(Long productId, ProductDTO productDTO);

    /**
     * Supprimer un produit
     */
    void deleteProduct(Long productId);

    /**
     * Mettre à jour l'image d'un produit
     */
    ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException;
}

