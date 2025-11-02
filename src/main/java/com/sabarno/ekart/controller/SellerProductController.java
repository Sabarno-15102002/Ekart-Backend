package com.sabarno.ekart.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.exception.ProductException;
import com.sabarno.ekart.exception.SellerException;
import com.sabarno.ekart.request.CreateProductRequest;
import com.sabarno.ekart.service.ProductService;
import com.sabarno.ekart.service.SellerService;

@RestController
@RequestMapping("/api/seller/products")
public class SellerProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private SellerService sellerService;

    @GetMapping()
    public ResponseEntity<List<Product>> getProductBySellerId(
        @RequestHeader("Authorization") String jwt
    ) throws ProductException, SellerException {
        Seller seller = sellerService.getSellerProfile(jwt);
        List<Product> products = productService.getProductsBySeller(seller.getId());
        return ResponseEntity.ok(products);
    }

    @PostMapping()
    public ResponseEntity<Product> createProduct(
        @RequestHeader("Authorization") String jwt,
        @RequestBody CreateProductRequest request
    ) throws ProductException, SellerException {
        Seller seller = sellerService.getSellerProfile(jwt);
        Product createdProduct = productService.createProduct(request, seller);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(
        @PathVariable UUID productId
    ){
        try {
            productService.deleteProduct(productId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ProductException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/{productId}")
    public ResponseEntity<Void> updateProduct(
        @PathVariable UUID productId,
        @RequestBody Product updatedProduct
    ){
        try {
            productService.updateProduct(productId, updatedProduct);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ProductException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    
}
