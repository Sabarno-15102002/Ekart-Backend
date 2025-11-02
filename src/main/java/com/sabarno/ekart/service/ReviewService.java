package com.sabarno.ekart.service;

import java.util.List;
import java.util.UUID;

import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.Review;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.request.CreateReviewRequest;

public interface ReviewService {

    Review createReview(CreateReviewRequest request, User user, Product product);   
    List<Review> getReviewByProductId(UUID productId);
    Review updateReview(UUID reviewId, String reviewtext, Double rating, UUID userId) throws Exception;
    void deleteReview(UUID reviewId, UUID userId) throws Exception;
    Review getReviewById(UUID reviewid) throws Exception;
}
