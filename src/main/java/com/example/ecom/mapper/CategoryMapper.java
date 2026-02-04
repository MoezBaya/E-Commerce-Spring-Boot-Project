package com.example.ecom.mapper;

import com.example.ecom.model.Category;
import com.example.ecom.payload.CategoryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CategoryMapper {

    @Mapping(source = "categoryId", target = "id")
    CategoryDTO toDto(Category category);

    @Mapping(source = "id", target = "categoryId")
    Category toEntity(CategoryDTO categoryDTO);
}
