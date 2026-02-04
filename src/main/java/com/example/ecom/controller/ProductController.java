package com.example.ecom.controller;

import com.example.ecom.config.AppConstants;
import com.example.ecom.exceptions.APIException;
import com.example.ecom.payload.ProductDTO;
import com.example.ecom.payload.ProductResponse;
import com.example.ecom.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Autowired
    private ProductService productService;

    // ==================== CRÉER UN PRODUIT ====================
    @PostMapping("/admin/categories/{categoryId}/product")
    public ResponseEntity<ProductDTO> addProduct(
            @PathVariable Long categoryId,
            @Valid @RequestBody ProductDTO productDTO) {

        ProductDTO savedProduct = productService.saveProduct(categoryId, productDTO);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    // ==================== OBTENIR TOUS LES PRODUITS ====================
    @GetMapping("/public/products")
    public ResponseEntity<ProductResponse> getAllProducts(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.SORT_PRODUCTS_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.SORT_DIR) String sortDir) {

        // Validation de page et taille
        if (page < 0) {
            throw new APIException("Page number cannot be negative");
        }
        int maxPageSize = 100;
        size = Math.min(size, maxPageSize);
        if (size <= 0) {
            throw new APIException("Page size must be greater than zero");
        }

        // Validation du champ de tri
        List<String> validSortFields = Arrays.asList("productName", "price", "discount");
        if (!validSortFields.contains(sortBy)) {
            throw new APIException("Invalid sort field: " + sortBy);
        }

        Pageable pageable = PageRequest.of(
                page ,
                size,
                sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending()
        );

        ProductResponse response = productService.getAllProducts(pageable);
        return ResponseEntity.ok(response);
    }

    // ==================== OBTENIR LES PRODUITS PAR CATÉGORIE ====================
    @GetMapping("/public/categories/{categoryId}/products")
    public ResponseEntity<ProductResponse> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.SORT_PRODUCTS_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.SORT_DIR) String sortDir) {

        // Validation de page et taille
        if (page < 0) {
            throw new APIException("Page number cannot be negative");
        }
        int maxPageSize = 100;
        size = Math.min(size, maxPageSize);
        if (size <= 0) {
            throw new APIException("Page size must be greater than zero");
        }

        // Validation du champ de tri
        List<String> validSortFields = Arrays.asList("productName", "price", "discount");
        if (!validSortFields.contains(sortBy)) {
            throw new APIException("Invalid sort field: " + sortBy);
        }

        Pageable pageable = PageRequest.of(
                page ,
                size,
                sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending()
        );

        ProductResponse response = productService.getProductsByCategory(categoryId, pageable);
        return ResponseEntity.ok(response);
    }

    // ==================== RECHERCHER DES PRODUITS PAR MOT-CLÉ ====================
    @GetMapping("/public/products/search")
    public ResponseEntity<ProductResponse> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.SORT_PRODUCTS_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.SORT_DIR) String sortDir) {

        // Validation de page et taille
        if (page < 0) {
            throw new APIException("Page number cannot be negative");
        }
        int maxPageSize = 100;
        size = Math.min(size, maxPageSize);
        if (size <= 0) {
            throw new APIException("Page size must be greater than zero");
        }

        // Validation du champ de tri
        List<String> validSortFields = Arrays.asList("productName", "price", "discount");
        if (!validSortFields.contains(sortBy)) {
            throw new APIException("Invalid sort field: " + sortBy);
        }

        Pageable pageable = PageRequest.of(
                page ,
                size,
                sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending()
        );

        ProductResponse response = productService.searchProducts(keyword, pageable);
        return ResponseEntity.ok(response);
    }

    // ==================== METTRE À JOUR UN PRODUIT ====================
    @PutMapping("/products/{productId}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductDTO productDTO) {

        ProductDTO updatedProduct = productService.updateProduct(productId, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    // ==================== SUPPRIMER UN PRODUIT ====================
    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }

    // ==================== METTRE À JOUR L'IMAGE DU PRODUIT ====================
    @PutMapping("/products/{productId}/image")
    public ResponseEntity<ProductDTO> updateProductImage(
            @PathVariable Long productId,
            @RequestParam("image") MultipartFile image) throws IOException {

        ProductDTO updatedProduct = productService.updateProductImage(productId, image);
        return ResponseEntity.ok(updatedProduct);
    }
}
