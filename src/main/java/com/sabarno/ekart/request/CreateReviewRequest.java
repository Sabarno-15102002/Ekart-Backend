package com.sabarno.ekart.request;

import java.util.List;

import lombok.Data;

@Data
public class CreateReviewRequest {
    private String reviewText;
    private Double rating;
    private List<String> productImages;
}
