package com.faisalali.ecommerce.repository;

import com.faisalali.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    // 🔹 Find product by exact name (only active)
    Optional<Product> findByNameAndActiveTrue(String name);

    // 🔹 Find all products belonging to a specific brand (only active)
    List<Product> findByBrandAndActiveTrue(String brand);

    // 🔹 Find all products belonging to a category (only active)
    List<Product> findByCategoryAndActiveTrue(String category);

    // 🔹 Find product by SKU (only active)
    Optional<Product> findBySkuAndActiveTrue(String sku);

    // 🔹 Search for products with name containing keyword (case-insensitive, only active)
    List<Product> findByNameContainingIgnoreCaseAndActiveTrue(String keyword);

    // 🔹 Search for products by partial brand name (only active)
    List<Product> findByBrandContainingIgnoreCaseAndActiveTrue(String brandPart);

    // 🔹 Search by partial category (only active)
    List<Product> findByCategoryContainingIgnoreCaseAndActiveTrue(String category);

    // ✅ Distinct categories directly from DB (only active)
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.active = true AND p.category IS NOT NULL ORDER BY p.category ASC")
    List<String> findDistinctCategories();

    // ✅ Distinct brands directly from DB (only active)
    @Query("SELECT DISTINCT p.brand FROM Product p WHERE p.active = true AND p.brand IS NOT NULL ORDER BY p.brand ASC")
    List<String> findDistinctBrands();

    // ✅ Top-selling products (lowest stock first, only active)
    @Query(value = "SELECT * FROM products WHERE active = true AND stock > 0 ORDER BY stock ASC LIMIT ?1", nativeQuery = true)
    List<Product> findTopSellingProducts(int limit);

    // ✅ Recent products by creation date (only active)
    @Query(value = "SELECT * FROM products WHERE active = true ORDER BY created_at DESC LIMIT ?1", nativeQuery = true)
    List<Product> findRecentProducts(int limit);

    // ✅ Featured products (highest price first, only active)
    @Query(value = "SELECT * FROM products WHERE active = true ORDER BY price DESC LIMIT ?1", nativeQuery = true)
    List<Product> findFeaturedProducts(int limit);

    // 🔹 Get all products cheaper than given price (only active)
    List<Product> findByPriceLessThanAndActiveTrue(Double price);

    // 🔹 Get all products costlier than given price (only active)
    List<Product> findByPriceGreaterThanAndActiveTrue(Double price);

    // 🔹 Get all products in a specific price range (only active)
    List<Product> findByPriceBetweenAndActiveTrue(Double minPrice, Double maxPrice);

    // 🔹 Get all products that are in stock (only active)
    List<Product> findByStockGreaterThanAndActiveTrue(int stock);

    // 🔹 Get products with exact stock (only active)
    List<Product> findByStockAndActiveTrue(int stock);

    // 🔹 Find products by multiple categories (only active)
    List<Product> findByCategoryInAndActiveTrue(List<String> categories);

    // 🔹 Custom query — available (active) products sorted by price
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.stock > 0 ORDER BY p.price DESC")
    List<Product> findAvailableProductsSortedByPriceDesc();

    // 🔹 Native query — affordable products in category (only active)
    @Query(value = "SELECT * FROM products WHERE active = true AND category = ?1 AND price < ?2", nativeQuery = true)
    List<Product> findAffordableProductsInCategory(String category, double maxPrice);
}