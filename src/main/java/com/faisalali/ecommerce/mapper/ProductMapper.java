package com.faisalali.ecommerce.mapper;

import com.faisalali.ecommerce.dto.ProductDTO;
import com.faisalali.ecommerce.entity.Product;
import lombok.experimental.UtilityClass;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ProductMapper — responsible for converting between Product entity and DTO.
 * ✅ Follows Flipkart coding standards:
 *   - Stateless and pure
 *   - Defensive null handling
 *   - Minimal field-level decisions inside mapping
 *   - Update operations handled through safe patch method
 */
@UtilityClass
public class ProductMapper {

    public ProductDTO toDTO(Product entity) {
        if (entity == null) {
            return null;
        }

        return ProductDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .sku(entity.getSku())
                .brand(entity.getBrand())
                .description(entity.getDescription())
                .specification(entity.getSpecification())
                .price(entity.getPrice())
                .stock(entity.getStock())
                .category(entity.getCategory())
                .type(entity.getType())
                .imageUrl(entity.getImageUrl())
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public Product toEntity(ProductDTO dto) {
        if (dto == null) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        return Product.builder()
                .name(dto.getName())
                .sku(dto.getSku())
                .brand(dto.getBrand())
                .description(dto.getDescription())
                .specification(dto.getSpecification())
                .price(dto.getPrice())
                .stock(dto.getStock())
                .category(dto.getCategory())
                .type(dto.getType())
                .imageUrl(dto.getImageUrl())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public List<ProductDTO> toDTOList(List<Product> entities) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        return entities.stream()
                .filter(Objects::nonNull)
                .map(ProductMapper::toDTO)
                .collect(Collectors.toList());
    }

    public void updateEntityFromDto(ProductDTO dto, Product entity) {
        if (dto == null || entity == null) {
            return;
        }

        if (isValid(dto.getName())) entity.setName(dto.getName());
        if (isValid(dto.getSku())) entity.setSku(dto.getSku());
        if (isValid(dto.getBrand())) entity.setBrand(dto.getBrand());
        if (isValid(dto.getDescription())) entity.setDescription(dto.getDescription());
        if (isValid(dto.getSpecification())) entity.setSpecification(dto.getSpecification());
        if (dto.getPrice() > 0) entity.setPrice(dto.getPrice());
        if (dto.getStock() >= 0) entity.setStock(dto.getStock());
        if (isValid(dto.getCategory())) entity.setCategory(dto.getCategory());
        if (isValid(dto.getType())) entity.setType(dto.getType());
        if (isValid(dto.getImageUrl())) entity.setImageUrl(dto.getImageUrl());
    }
    private boolean isValid(String value) {
        return value != null && !value.isBlank();
    }
}
