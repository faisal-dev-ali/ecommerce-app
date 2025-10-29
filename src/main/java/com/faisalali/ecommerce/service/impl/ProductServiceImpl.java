package com.faisalali.ecommerce.service.impl;

import com.faisalali.ecommerce.dto.PaginatedResponse;
import com.faisalali.ecommerce.dto.ProductDTO;
import com.faisalali.ecommerce.dto.ProductFilterRequest;
import com.faisalali.ecommerce.entity.Product;
import com.faisalali.ecommerce.exception.DatabaseAccessException;
import com.faisalali.ecommerce.exception.InvalidRequestException;
import com.faisalali.ecommerce.exception.ProductNotFoundException;
import com.faisalali.ecommerce.mapper.ProductMapper;
import com.faisalali.ecommerce.repository.ProductRepository;
import com.faisalali.ecommerce.service.ProductService;
import com.faisalali.ecommerce.specification.ProductSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductServiceImpl.class);
    private final ProductRepository productRepository;

    @Override
    public ProductDTO addProduct(ProductDTO productDTO) {
        LOGGER.info("Attempting to save product with SKU: {}", productDTO.getSku());

        Optional<Product> existing = productRepository.findBySkuAndActiveTrue(productDTO.getSku());
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Product with SKU '" + productDTO.getSku() + "' already exists!");
        }

        try {
            Product product = ProductMapper.toEntity(productDTO);
            Product saved = productRepository.save(product);

            LOGGER.info("Product saved successfully with ID: {}", saved.getId());
            return ProductMapper.toDTO(saved);

        } catch (DataIntegrityViolationException e) {
            LOGGER.error(" Database constraint violation while saving product: {}", e.getMessage());
            throw new RuntimeException("Failed to save product due to database constraint.");
        } catch (Exception e) {
            LOGGER.error("Unexpected error while saving product: {}", e.getMessage(), e);
            throw new RuntimeException("An unexpected error occurred while saving product.");
        }
    }

    @Override
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO dto) {

        // ✅ 1. Fetch product or throw not found
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        ProductMapper.updateEntityFromDto(dto, entity);

        // ✅ 4. Return updated DTO
        return ProductMapper.toDTO(entity);
    }


    @Override
    public ProductDTO getProductById(Long id) {

        Product entity = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        return ProductMapper.toDTO(entity);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product entity = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
        entity.setActive(false);
    }

    @Override
    public PaginatedResponse<ProductDTO> getFilteredProducts(ProductFilterRequest filter) {
        // ✅ 1. Validate request
        if (filter == null) {
            throw new InvalidRequestException("Filter request cannot be null");
        }

        int limit = (filter.getLimit() <= 0) ? 20 : filter.getLimit();
        int offset = Math.max(filter.getOffset(), 0);
        int page = offset / limit;

        // ✅ 2. Defensive sort handling
        Sort sort = Sort.unsorted();
        if (filter.getSortBy() != null && !filter.getSortBy().isBlank()) {
            try {
                sort = Sort.by(
                        Sort.Direction.fromString(
                                filter.getSortDirection() != null ? filter.getSortDirection() : "asc"
                        ),
                        filter.getSortBy()
                );
            } catch (IllegalArgumentException ex) {
                LOGGER.warn("Invalid sort direction '{}', defaulting to ASC", filter.getSortDirection());
                throw new InvalidRequestException("Invalid sort direction. Allowed values: ASC or DESC");
            }
        }

        // ✅ 3. Build specification safely
        Specification<Product> specification;
        try {
            specification = ProductSpecification.buildSpecification(filter);
        } catch (Exception ex) {
            throw new InvalidRequestException("Invalid filter parameters provided.", ex);
        }

        // ✅ 4. Pagination setup
        Pageable pageable = PageRequest.of(page, limit, sort);

        // ✅ 5. Database call with base exception
        Page<Product> productPage;
        try {
            productPage = productRepository.findAll(specification, pageable);
        } catch (Exception e) {
            LOGGER.error("Database error while fetching filtered products", e);
            throw new DatabaseAccessException("Failed to fetch products from database.", e);
        }

        // ✅ 6. Empty result handling
        if (productPage.isEmpty()) {
            LOGGER.info("No products found matching filter: {}", filter);
            throw new ProductNotFoundException("No products found matching the given filter criteria.");
        }

        // ✅ 7. Map entities to DTOs
        return PaginatedResponse.<ProductDTO>builder()
                .data(ProductMapper.toDTOList(productPage.getContent()))
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .currentPage(page)
                .pageSize(limit)
                .build();
    }

    @Override
    public List<ProductDTO> searchProducts(String keyword) {
        // ✅ 1. Handle blank or null keyword
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty");
        }

        // ✅ 2. Fetch products matching keyword in name, brand, or category
        List<Product> results;
        try {
            results = productRepository.findByNameContainingIgnoreCaseAndActiveTrue(keyword);

            // Optional: Expand search to brand & category for more relevance
            results.addAll(productRepository.findByBrandContainingIgnoreCaseAndActiveTrue(keyword));
            results.addAll(productRepository.findByCategoryContainingIgnoreCaseAndActiveTrue(keyword));

            // Remove duplicates if the same product matches multiple fields
            results = results.stream()
                    .distinct()
                    .toList();

        } catch (Exception e) {
            LOGGER.error("Error during product search for keyword: {}", keyword, e);
            throw new RuntimeException("Failed to perform product search. Please try again later.");
        }

        // ✅ 3. Handle no results
        if (results.isEmpty()) {
            LOGGER.info("No products found for search keyword: {}", keyword);
            return Collections.emptyList();
        }

        // ✅ 4. Map to DTOs
        return ProductMapper.toDTOList(results);
    }


    @Override
    public List<ProductDTO> getProductsByCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty");
        }

        try {
            List<Product> products = productRepository.findByCategoryAndActiveTrue(category);
            if (products.isEmpty()) {
                throw new ProductNotFoundException("No products found for category: " + category);
            }
            return ProductMapper.toDTOList(products);
        } catch (Exception e) {
            LOGGER.error("Error fetching products by category: {}", category, e);
            throw new RuntimeException("Failed to fetch products for category: " + category, e);
        }
    }

    @Override
    public List<ProductDTO> getProductsByBrand(String brand) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be empty");
        }

        try {
            List<Product> products = productRepository.findByBrandAndActiveTrue(brand);
            if (products.isEmpty()) {
                throw new ProductNotFoundException("No products found for brand: " + brand);
            }
            return ProductMapper.toDTOList(products);
        } catch (Exception e) {
            LOGGER.error("Error fetching products by brand: {}", brand, e);
            throw new RuntimeException("Failed to fetch products for brand: " + brand, e);
        }
    }

    @Override
    public ProductDTO updateStock(Long id, int newStock) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid product ID");
        if (newStock < 0) throw new IllegalArgumentException("Stock cannot be negative");

        try {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

            product.setStock(newStock);
            Product saved = productRepository.save(product);

            return ProductMapper.toDTO(saved);
        } catch (Exception e) {
            LOGGER.error("Error updating stock for product ID {}", id, e);
            throw new RuntimeException("Failed to update product stock", e);
        }
    }

    @Override
    public List<ProductDTO> getLowStockProducts(int threshold) {
        if (threshold <= 0) threshold = 10; // default threshold
        try {
            int finalThreshold = threshold;
            List<Product> products = productRepository.findByStockGreaterThanAndActiveTrue(0)
                    .stream()
                    .filter(p -> p.getStock() <= finalThreshold)
                    .toList();

            if (products.isEmpty()) {
                LOGGER.info("No low-stock products found (threshold: {})", threshold);
                return Collections.emptyList();
            }

            return ProductMapper.toDTOList(products);
        } catch (Exception e) {
            LOGGER.error("Error fetching low stock products", e);
            throw new RuntimeException("Failed to fetch low-stock products", e);
        }
    }

    @Override
    public List<ProductDTO> getOutOfStockProducts() {
        try {
            List<Product> products = productRepository.findByStockAndActiveTrue(0);

            if (products.isEmpty()) {
                LOGGER.info("No out-of-stock products found");
                return Collections.emptyList();
            }

            return ProductMapper.toDTOList(products);
        } catch (Exception e) {
            LOGGER.error("Error fetching out-of-stock products", e);
            throw new RuntimeException("Failed to fetch out-of-stock products", e);
        }
    }

    @Override
    public ProductDTO updatePrice(Long id, double newPrice) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid product ID");
        if (newPrice <= 0) throw new IllegalArgumentException("Price must be positive");

        try {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

            product.setPrice(newPrice);
            Product saved = productRepository.save(product);

            return ProductMapper.toDTO(saved);
        } catch (Exception e) {
            LOGGER.error("Error updating price for product ID {}", id, e);
            throw new RuntimeException("Failed to update product price", e);
        }
    }

    @Override
    @Cacheable("categories")
    public List<String> getAllCategories() {
        try {
            List<String> categories = productRepository.findDistinctCategories();
            if (categories.isEmpty()) {
                LOGGER.info("No categories found in database");
                return Collections.emptyList();
            }
            return categories;
        } catch (Exception e) {
            LOGGER.error("Error fetching all categories", e);
            throw new RuntimeException("Failed to fetch categories", e);
        }
    }

    @Override
    @Cacheable("brands")
    public List<String> getAllBrands() {
        try {
            List<String> brands = productRepository.findDistinctBrands();
            if (brands.isEmpty()) {
                LOGGER.info("No brands found in database");
                return Collections.emptyList();
            }
            return brands;
        } catch (Exception e) {
            LOGGER.error("Error fetching all brands", e);
            throw new RuntimeException("Failed to fetch brands", e);
        }
    }

    @Override
    public List<ProductDTO> getTopSellingProducts(int limit) {
        try {
            if (limit <= 0) limit = 10;
            List<Product> products = productRepository.findTopSellingProducts(limit);
            return ProductMapper.toDTOList(products);
        } catch (Exception e) {
            LOGGER.error("Error fetching top-selling products", e);
            throw new DatabaseAccessException("Failed to fetch top-selling products", e);
        }
    }


    @Override
    public List<ProductDTO> getRecentProducts(int limit) {
        try {
            if (limit <= 0) limit = 10;
            List<Product> products = productRepository.findRecentProducts(limit);
            return ProductMapper.toDTOList(products);
        } catch (Exception e) {
            LOGGER.error("Error fetching recent products", e);
            throw new DatabaseAccessException("Failed to fetch recent products", e);
        }
    }

    @Override
    public List<ProductDTO> getFeaturedProducts() {
        try {
            Pageable pageable = PageRequest.of(0, 10, Sort.by("price").descending());
            List<Product> products = productRepository.findAll(pageable).getContent();
            return ProductMapper.toDTOList(products);
        } catch (Exception e) {
            LOGGER.error("Error fetching featured products", e);
            throw new RuntimeException("Failed to fetch featured products", e);
        }
    }
}
