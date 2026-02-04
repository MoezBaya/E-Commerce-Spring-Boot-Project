package com.example.ecom.mapper;

import com.example.ecom.model.Product;
import com.example.ecom.payload.ProductDTO;
import com.example.ecom.payload.ProductResponse;
import org.mapstruct.*;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductMapper {

    //
    ProductDTO toDto(Product product);

    //
    Product toEntity(ProductDTO productDTO);

    //
    @Mapping(target = "productId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "specialPrice", ignore = true)
    void updateEntityFromDto(ProductDTO dto, @MappingTarget Product product);

    //
    default ProductResponse toProductResponse(Page<Product> productsPage) {
        List<ProductDTO> content = productsPage.getContent()
                .stream()
                .map(this::toDto)
                .toList();

        ProductResponse response = new ProductResponse();
        response.setContent(content);
        response.setPageNumber(productsPage.getNumber());
        response.setPageSize(productsPage.getSize());
        response.setTotalElements(productsPage.getTotalElements());
        response.setTotalPages(productsPage.getTotalPages());
        response.setLastPage(productsPage.isLast());

        return response;
    }
}