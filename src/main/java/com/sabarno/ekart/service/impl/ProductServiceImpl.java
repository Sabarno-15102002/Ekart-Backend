package com.sabarno.ekart.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.Category;
import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.exception.ProductException;
import com.sabarno.ekart.repository.CategoryRepository;
import com.sabarno.ekart.repository.ProductRepository;
import com.sabarno.ekart.request.CreateProductRequest;
import com.sabarno.ekart.service.ProductService;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public Product createProduct(CreateProductRequest createProductRequest, Seller seller) throws ProductException {

        Category category1 = categoryRepository.findByCategoryId(createProductRequest.getCategory());
        if (category1 == null) {
            Category newCategory = new Category();
            newCategory.setCategoryId(createProductRequest.getCategory());
            newCategory.setCategoryId(createProductRequest.getCategory());
            newCategory.setLevel(1);
            category1 = categoryRepository.save(newCategory);
        }

        Category category2 = categoryRepository.findByCategoryId(createProductRequest.getCategory2());
        if (category2 == null) {
            Category newCategory = new Category();
            newCategory.setCategoryId(createProductRequest.getCategory2());
            newCategory.setCategoryId(createProductRequest.getCategory2());
            newCategory.setLevel(1);
            newCategory.setParentCategory(category1);
            category2 = categoryRepository.save(newCategory);
        }

        Category category3 = categoryRepository.findByCategoryId(createProductRequest.getCategory3());
        if (category3 == null) {
            Category newCategory = new Category();
            newCategory.setCategoryId(createProductRequest.getCategory3());
            newCategory.setCategoryId(createProductRequest.getCategory3());
            newCategory.setLevel(1);
            newCategory.setParentCategory(category1);
            category3 = categoryRepository.save(newCategory);
        }

        int discountPercentage = calculateDiscountPercentage(createProductRequest.getMRP(),
                createProductRequest.getSellingPrice());
        Product product = new Product();
        product.setSeller(seller);
        product.setCategory(category3);
        product.setDescription(createProductRequest.getDescription());
        product.setColor(createProductRequest.getColor());
        product.setCreatedAt(LocalDateTime.now());
        product.setTitle(createProductRequest.getTitle());
        product.setSellingPrice(createProductRequest.getSellingPrice());
        product.setMRP(createProductRequest.getMRP());
        product.setSizes(createProductRequest.getSizes());
        product.setImages(createProductRequest.getImages());
        product.setDiscountPercentage(discountPercentage);

        return productRepository.save(product);
    }

    private int calculateDiscountPercentage(double mrp, double sellingPrice) {
        if (mrp <= 0) {
            throw new IllegalArgumentException("MRP must be greater than zero");
        }
        double discount = ((mrp - sellingPrice) / mrp) * 100;
        return (int) Math.round(discount);
    }

    @Override
    public void deleteProduct(UUID productId) throws ProductException {
        Product product = getProductById(productId);
        productRepository.delete(product);
    }

    @Override
    public Product updateProduct(UUID productId, Product product) throws ProductException {
        Product existingProduct = getProductById(productId);
        existingProduct.setTitle(product.getTitle());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setMRP(product.getMRP());
        existingProduct.setSellingPrice(product.getSellingPrice());
        existingProduct.setColor(product.getColor());
        existingProduct.setImages(product.getImages());
        existingProduct.setSizes(product.getSizes());
        return productRepository.save(existingProduct);
    }

    @Override
    public Product getProductById(UUID productId) throws ProductException {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ProductException("Product not found with id: " + productId));
    }

    @Override
    public List<Product> searchProducts(String query) {
        return productRepository.searchProduct(query);
    }

    @Override
    public Page<Product> getAllProducts(String category, String brand, String color, String sizes, Integer minPrice,
            Integer maxPrice, Integer minDiscount, String sortBy, String stock, Integer pageNumber) {
        Specification<Product> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (category != null) {
                Join<Product, Category> categoryJoin = root.join("category");
                predicates.add(criteriaBuilder.equal(categoryJoin.get("categoryId"), category));
            }
            if (color != null) {
                predicates.add(criteriaBuilder.equal(root.get("color"), color));
            }
            if (sizes != null) {
                predicates.add(criteriaBuilder.like(root.get("sizes"), "%" + sizes + "%"));
            }

            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("sellingPrice"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("sellingPrice"), maxPrice));
            }
            if (minDiscount != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("discountPercentage"), minDiscount));
            }
            if (stock != null) {
                predicates.add(criteriaBuilder.greaterThan(root.get("stock"), stock));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable;

        if (sortBy != null) {
            pageable = switch (sortBy) {
                case "price_low" ->
                    PageRequest.of(pageNumber != null ? pageNumber : 0, 10, Sort.by("sellingPrice").ascending());
                case "price_high" ->
                    PageRequest.of(pageNumber != null ? pageNumber : 0, 10, Sort.by("sellingPrice").descending());
                default -> PageRequest.of(pageNumber != null ? pageNumber : 0, 10, Sort.unsorted());
            };
        } else {
            pageable = PageRequest.of(pageNumber != null ? pageNumber : 0, 10, Sort.unsorted());
        }

        return productRepository.findAll(spec, pageable);
    }

    @Override
    public List<Product> getProductsBySeller(UUID sellerId) throws ProductException {
        return productRepository.findBySellerId(sellerId);
    }

}
