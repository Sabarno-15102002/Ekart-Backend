package com.sabarno.ekart.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.exception.ProductException;
import com.sabarno.ekart.request.CreateProductRequest;

public interface ProductService {

    public Product createProduct(CreateProductRequest createProductRequest, Seller seller) throws ProductException;
    public void deleteProduct(UUID productId) throws ProductException;
    public Product updateProduct(UUID productId, Product product) throws ProductException;
    public Product getProductById(UUID productId) throws ProductException;
    public List<Product> searchProducts(String query);
    public Page<Product> getAllProducts(
        String category,
        String brand,
        String color,
        String sizes,
        Integer minPrice,
        Integer maxPrice,
        Integer minDiscount,
        String sortBy,
        String stock,
        Integer pageNumber
    );
    public List<Product> getProductsBySeller(UUID sellerId) throws ProductException;

}
