package com.sabarno.ekart.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, UUID>{

    List<Review> findByProductId(UUID productId);
}
