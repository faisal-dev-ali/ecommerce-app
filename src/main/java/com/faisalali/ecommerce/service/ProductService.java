package com.faisalali.ecommerce.service;

import com.faisalali.ecommerce.dto.PaginatedResponse;
import com.faisalali.ecommerce.dto.ProductDTO;
import com.faisalali.ecommerce.dto.ProductFilterRequest;

import java.util.List;

public interface ProductService {

    // CRUD
    ProductDTO addProduct(ProductDTO productDTO);
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    ProductDTO getProductById(Long id);
    void deleteProduct(Long id);

    // Filters & Search
    PaginatedResponse<ProductDTO> getFilteredProducts(ProductFilterRequest filter);
    List<ProductDTO> searchProducts(String keyword);
    List<ProductDTO> getProductsByCategory(String category);
    List<ProductDTO> getProductsByBrand(String brand);

    // Stock management
    ProductDTO updateStock(Long id, int newStock);
    List<ProductDTO> getLowStockProducts(int threshold);
    List<ProductDTO> getOutOfStockProducts();

    // Pricing
    ProductDTO updatePrice(Long id, double newPrice);

    // Metadata
    List<String> getAllCategories();
    List<String> getAllBrands();

    // Analytics
    List<ProductDTO> getTopSellingProducts(int limit);
    List<ProductDTO> getRecentProducts(int limit);
    List<ProductDTO> getFeaturedProducts();
}
