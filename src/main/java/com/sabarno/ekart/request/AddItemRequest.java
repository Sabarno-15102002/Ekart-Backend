package com.sabarno.ekart.request;

import java.util.UUID;

import lombok.Data;

@Data
public class AddItemRequest {

    private String size;
    private int quantity;
    private UUID productId;
}
