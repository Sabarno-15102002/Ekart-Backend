package com.sabarno.ekart.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.Review;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.request.CreateReviewRequest;
import com.sabarno.ekart.response.ApiResponse;
import com.sabarno.ekart.service.ProductService;
import com.sabarno.ekart.service.ReviewService;
import com.sabarno.ekart.service.UserService;

@RestController
@RequestMapping("/api")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;


    @GetMapping("/products/{productId}/reviews")
    public ResponseEntity<List<Review>> getReviewsByProductId(
        @PathVariable UUID productId
    ){
        List<Review> reviews = reviewService.getReviewByProductId(productId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @PostMapping("/products/{productId}/reviews")
    public ResponseEntity<Review> writeReview(
        @RequestBody CreateReviewRequest request,
        @PathVariable UUID productId,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        Product product = productService.getProductById(productId);

        Review review = reviewService.createReview(request, user, product);

        return new ResponseEntity<>(review, HttpStatus.OK);
    }

    @PatchMapping("/review/{reviewId}")
    public ResponseEntity<Review> updateReview(
        @RequestBody CreateReviewRequest request,
        @PathVariable UUID reviewId,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        Review review = reviewService.updateReview(
                                reviewId, 
                                request.getReviewText(),
                                request.getRating(),
                                user.getId()
                                );

        return new ResponseEntity<>(review, HttpStatus.OK);
    }

    @DeleteMapping("/review/{reviewId}")
    public ResponseEntity<ApiResponse> deleteReview(
        @PathVariable UUID reviewId,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        reviewService.deleteReview(reviewId,user.getId());

        ApiResponse res = new ApiResponse();
        res.setMessage("Deleted Review");

        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
