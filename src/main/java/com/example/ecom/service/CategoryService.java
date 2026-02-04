package com.example.ecom.service;


import com.example.ecom.payload.CategoryDTO;
import com.example.ecom.payload.CategoryResponse;
import com.example.ecom.model.Category;

public interface CategoryService {
    CategoryResponse findAll(Integer pageNumber,Integer pageSize, String sortBy , String sortOrder);
    CategoryDTO saveCategory(CategoryDTO categoryDTO);

    CategoryDTO deleteCategory(Long categoryId);

    CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId);

    Category getCategoryById(Long categoryId);
}
