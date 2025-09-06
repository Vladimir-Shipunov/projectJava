package com.mpt.journal.repository;

import com.mpt.journal.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
    List<ProductEntity> findByNameContainingIgnoreCase(String name);
    List<ProductEntity> findByDescriptionContainingIgnoreCase(String description);
    List<ProductEntity> findByPrice(Double price);
    
    // Новые методы
    List<ProductEntity> findByCategoryId(Long categoryId);
    List<ProductEntity> findByManufacturerId(Long manufacturerId);
    
    @Query("SELECT p FROM ProductEntity p ORDER BY p.createdAt DESC LIMIT 8")
    List<ProductEntity> findTop8ByOrderByCreatedAtDesc();
    
    @Query("SELECT p FROM ProductEntity p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<ProductEntity> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(@Param("query") String query, @Param("query") String query2);
}