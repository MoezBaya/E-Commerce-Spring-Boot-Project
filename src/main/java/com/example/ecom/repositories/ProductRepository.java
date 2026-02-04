package com.example.ecom.repositories;

import com.example.ecom.model.Category;
import com.example.ecom.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByProductNameIgnoreCase(String productName);

    Page<Product> findByProductNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<Product> findByCategory(Category category, Pageable pageable);

    // Optionnel : pour tri par prix directement dans la requête
    Page<Product> findByCategoryOrderByPriceAsc(Category category, Pageable pageable);
}
