package com.faisalali.ecommerce.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductFilterRequest {
    private String name;
    private String brand;
    private String category;
    private List<String> categories;
    private Double minPrice;
    private Double maxPrice;
    private Integer minStock;
    private String type;              // "PHYSICAL"
    private String sortBy;            // "price", "name", "brand"
    private String sortDirection;     // "asc" or "desc"
    // ✅ Only lightweight validation for pagination
    @Min(value = 0, message = "Offset cannot be negative")
    private int offset = 0;

    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 100, message = "Limit cannot exceed 100")
    private int limit = 20;
    private boolean onlyActive = false;
}
