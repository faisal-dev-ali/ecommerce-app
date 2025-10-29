package com.faisalali.ecommerce.controller;

import com.faisalali.ecommerce.dto.*;
import com.faisalali.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product APIs", description = "Operations related to product creation, retrieval, filtering, and management")
public class ProductController {

    private final ProductService productService;

    @Operation(
            summary = "Add a new product",
            description = "Creates a new product record in the catalog.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Product created successfully",
                            content = @Content(schema = @Schema(implementation = ProductDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid product data"),
                    @ApiResponse(responseCode = "409", description = "Duplicate SKU or constraint violation")
            }
    )
    @PostMapping
    public ResponseEntity<ServiceResponse<ProductDTO>> addProduct(@Valid @RequestBody ProductDTO productDTO) {
        ProductDTO created = productService.addProduct(productDTO);
        return ResponseEntity.ok(ServiceResponse.<ProductDTO>builder()
                .status(true)
                .message("Product added successfully")
                .data(created)
                .timestamp(LocalDateTime.now())
                .build());
    }


    // 🟢 2️⃣ Update Product
    @Operation(summary = "Update product details", description = "Partially or fully update product attributes by ID")
    @PutMapping("/{id}")
    public ResponseEntity<ServiceResponse<ProductDTO>> updateProduct(
            @Parameter(description = "Product ID to update", example = "101") @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {

        ProductDTO updated = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(ServiceResponse.<ProductDTO>builder()
                .status(true)
                .message("Product updated successfully")
                .data(updated)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 3️⃣ Get Product by ID
    @Operation(summary = "Fetch product by ID", description = "Retrieve detailed product information by product ID")
    @GetMapping("/{id}")
    public ResponseEntity<ServiceResponse<ProductDTO>> getProductById(
            @Parameter(description = "Product ID", example = "101") @PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(ServiceResponse.<ProductDTO>builder()
                .status(true)
                .message("Product retrieved successfully")
                .data(product)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 4️⃣ Delete Product (Soft Delete)
    @Operation(summary = "Delete product", description = "Soft deletes the product by marking it inactive")
    @DeleteMapping("/{id}")
    public ResponseEntity<ServiceResponse<Void>> deleteProduct(
            @Parameter(description = "Product ID", example = "101") @PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ServiceResponse.<Void>builder()
                .status(true)
                .message("Product deleted successfully")
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 5️⃣ Filter Products
    @Operation(summary = "Filter products", description = "Filter products dynamically by name, category, price, brand, or stock range")
    @PostMapping("/filter")
    public ResponseEntity<ServiceResponse<PaginatedResponse<ProductDTO>>> filterProducts(
            @Valid @RequestBody ProductFilterRequest filterRequest) {

        PaginatedResponse<ProductDTO> result = productService.getFilteredProducts(filterRequest);
        return ResponseEntity.ok(ServiceResponse.<PaginatedResponse<ProductDTO>>builder()
                .status(true)
                .message("Filtered products retrieved successfully")
                .data(result)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 6️⃣ Search Products
    @Operation(summary = "Search products", description = "Search products by keyword in name, brand, or category")
    @GetMapping("/search")
    public ResponseEntity<ServiceResponse<List<ProductDTO>>> searchProducts(
            @Parameter(in = ParameterIn.QUERY, description = "Keyword to search", example = "Apple iPhone") @RequestParam String keyword) {
        List<ProductDTO> products = productService.searchProducts(keyword);
        return ResponseEntity.ok(ServiceResponse.<List<ProductDTO>>builder()
                .status(true)
                .message("Search completed successfully")
                .data(products)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 7️⃣ Get Products by Category
    @Operation(summary = "Get products by category", description = "Retrieve all active products belonging to a specific category")
    @GetMapping("/category/{category}")
    public ResponseEntity<ServiceResponse<List<ProductDTO>>> getByCategory(
            @Parameter(description = "Category name", example = "Electronics") @PathVariable String category) {
        List<ProductDTO> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(ServiceResponse.<List<ProductDTO>>builder()
                .status(true)
                .message("Products fetched for category: " + category)
                .data(products)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 8️⃣ Get Products by Brand
    @Operation(summary = "Get products by brand", description = "Retrieve all products for a given brand")
    @GetMapping("/brand/{brand}")
    public ResponseEntity<ServiceResponse<List<ProductDTO>>> getByBrand(
            @Parameter(description = "Brand name", example = "Samsung") @PathVariable String brand) {
        List<ProductDTO> products = productService.getProductsByBrand(brand);
        return ResponseEntity.ok(ServiceResponse.<List<ProductDTO>>builder()
                .status(true)
                .message("Products fetched for brand: " + brand)
                .data(products)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 9️⃣ Update Stock
    @Operation(summary = "Update product stock", description = "Update available quantity for a specific product")
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ServiceResponse<ProductDTO>> updateStock(
            @Parameter(description = "Product ID", example = "101") @PathVariable Long id,
            @Parameter(in = ParameterIn.QUERY, description = "New stock value", example = "50") @RequestParam int stock) {
        ProductDTO updated = productService.updateStock(id, stock);
        return ResponseEntity.ok(ServiceResponse.<ProductDTO>builder()
                .status(true)
                .message("Stock updated successfully")
                .data(updated)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 🔟 Update Price
    @Operation(summary = "Update product price", description = "Modify the price of a product by ID")
    @PatchMapping("/{id}/price")
    public ResponseEntity<ServiceResponse<ProductDTO>> updatePrice(
            @Parameter(description = "Product ID", example = "101") @PathVariable Long id,
            @Parameter(in = ParameterIn.QUERY, description = "New price value", example = "15999.99") @RequestParam double price) {
        ProductDTO updated = productService.updatePrice(id, price);
        return ResponseEntity.ok(ServiceResponse.<ProductDTO>builder()
                .status(true)
                .message("Price updated successfully")
                .data(updated)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 11️⃣ Low Stock
    @Operation(summary = "Get low-stock products", description = "Retrieve all products below the given stock threshold")
    @GetMapping("/low-stock")
    public ResponseEntity<ServiceResponse<List<ProductDTO>>> getLowStockProducts(
            @Parameter(description = "Threshold value", example = "10") @RequestParam(defaultValue = "10") int threshold) {
        List<ProductDTO> products = productService.getLowStockProducts(threshold);
        return ResponseEntity.ok(ServiceResponse.<List<ProductDTO>>builder()
                .status(true)
                .message("Low-stock products retrieved successfully")
                .data(products)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 12️⃣ Out of Stock
    @Operation(summary = "Get out-of-stock products", description = "Retrieve all products with zero stock available")
    @GetMapping("/out-of-stock")
    public ResponseEntity<ServiceResponse<List<ProductDTO>>> getOutOfStockProducts() {
        List<ProductDTO> products = productService.getOutOfStockProducts();
        return ResponseEntity.ok(ServiceResponse.<List<ProductDTO>>builder()
                .status(true)
                .message("Out-of-stock products retrieved successfully")
                .data(products)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 13️⃣ Categories
    @Operation(summary = "List all categories", description = "Get distinct categories from the product catalog")
    @GetMapping("/categories")
    public ResponseEntity<ServiceResponse<List<String>>> getAllCategories() {
        List<String> categories = productService.getAllCategories();
        return ResponseEntity.ok(ServiceResponse.<List<String>>builder()
                .status(true)
                .message("Categories fetched successfully")
                .data(categories)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 14️⃣ Brands
    @Operation(summary = "List all brands", description = "Get distinct brands from the product catalog")
    @GetMapping("/brands")
    public ResponseEntity<ServiceResponse<List<String>>> getAllBrands() {
        List<String> brands = productService.getAllBrands();
        return ResponseEntity.ok(ServiceResponse.<List<String>>builder()
                .status(true)
                .message("Brands fetched successfully")
                .data(brands)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 15️⃣ Featured
    @Operation(summary = "Get featured products", description = "Fetch top-priced featured products for homepage display")
    @GetMapping("/featured")
    public ResponseEntity<ServiceResponse<List<ProductDTO>>> getFeaturedProducts() {
        List<ProductDTO> products = productService.getFeaturedProducts();
        return ResponseEntity.ok(ServiceResponse.<List<ProductDTO>>builder()
                .status(true)
                .message("Featured products fetched successfully")
                .data(products)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 16️⃣ Recent
    @Operation(summary = "Get recent products", description = "Retrieve recently added products sorted by creation date")
    @GetMapping("/recent")
    public ResponseEntity<ServiceResponse<List<ProductDTO>>> getRecentProducts(
            @Parameter(description = "Maximum results", example = "10") @RequestParam(defaultValue = "10") int limit) {
        List<ProductDTO> products = productService.getRecentProducts(limit);
        return ResponseEntity.ok(ServiceResponse.<List<ProductDTO>>builder()
                .status(true)
                .message("Recent products fetched successfully")
                .data(products)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🟢 17️⃣ Top Selling
    @Operation(summary = "Get top-selling products", description = "Retrieve the top N best-selling products based on stock movement")
    @GetMapping("/top-selling")
    public ResponseEntity<ServiceResponse<List<ProductDTO>>> getTopSellingProducts(
            @Parameter(description = "Maximum results", example = "10") @RequestParam(defaultValue = "10") int limit) {
        List<ProductDTO> products = productService.getTopSellingProducts(limit);
        return ResponseEntity.ok(ServiceResponse.<List<ProductDTO>>builder()
                .status(true)
                .message("Top-selling products fetched successfully")
                .data(products)
                .timestamp(LocalDateTime.now())
                .build());
    }
}