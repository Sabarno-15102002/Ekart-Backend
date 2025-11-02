package com.sabarno.ekart.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sabarno.ekart.entity.Product;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {
    List<Product> findBySellerId(UUID sellerId);

    @Query("SELECT p FROM Product p WHERE (:query is null or lower(p.title) LIKE lower(concat('%', :query, '%'))) " +
           "OR (:query is null or lower(p.category.name) LIKE lower(concat('%', :query, '%')))")
    List<Product> searchProduct(@Param("query") String query);
}
