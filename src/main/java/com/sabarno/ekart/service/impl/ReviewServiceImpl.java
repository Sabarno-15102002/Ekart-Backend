package com.sabarno.ekart.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.Review;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.repository.ReviewRepository;
import com.sabarno.ekart.request.CreateReviewRequest;
import com.sabarno.ekart.service.ReviewService;


@Service
public class ReviewServiceImpl implements ReviewService{

    @Autowired
    private ReviewRepository reviewRepository;

    @Override
    public Review createReview(CreateReviewRequest request, User user, Product product) {
        Review review = new Review();
        review.setUser(user);
        review.setReviewText(request.getReviewText());
        review.setRating(request.getRating());
        review.setProductImages(request.getProductImages());
        review.setProduct(product);
        product.getReviews().add(review);

        return reviewRepository.save(review);
    }

    @Override
    public List<Review> getReviewByProductId(UUID productId) {
        return reviewRepository.findByProductId(productId);
    }

    @Override
    public Review updateReview(UUID reviewId, String reviewtext, Double rating, UUID userId) throws Exception {
        Review review = getReviewById(reviewId);

        if(review.getUser().getId().equals(userId)){
            if(reviewtext != null) review.setReviewText(reviewtext);
            if(rating != null) review.setRating(rating);
            return reviewRepository.save(review);
        }
        throw new Exception("You can't update this review");
    }

    @Override
    public void deleteReview(UUID reviewId, UUID userId) throws Exception {
        Review review = getReviewById(reviewId);
        if(!review.getUser().getId().equals(userId)){
            throw new Exception("You can't delete this review");
        }
        reviewRepository.delete(review);
        
    }

    @Override
    public Review getReviewById(UUID reviewid) throws Exception {
        return reviewRepository.findById(reviewid).orElseThrow(() -> new Exception("Review Not Found"));
    }

}
