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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Deal;
import com.sabarno.ekart.response.ApiResponse;
import com.sabarno.ekart.service.DealService;

@RestController
@RequestMapping("/api/admin/deals")
public class DealController {

    @Autowired
    private DealService dealService;

    @GetMapping
    public ResponseEntity<List<Deal>> getDeals(){
        List<Deal> deals = dealService.getDeals();
        return new ResponseEntity<>(deals, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Deal> createDeals(
        @RequestBody Deal deal
    ){
        Deal createdDeal = dealService.createDeal(deal);
        return new ResponseEntity<>(createdDeal, HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Deal> updateDeal(
        @PathVariable UUID id,
        @RequestBody Deal deal
    ) throws Exception{
        Deal updatedDeal = dealService.updateDeal(id, deal);
        return new ResponseEntity<>(updatedDeal, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteDeal(
        @PathVariable UUID id
    ) throws Exception{
        dealService.deleteDeal(id);
        ApiResponse res = new ApiResponse();
        res.setMessage("Deal Deleted");
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

}
