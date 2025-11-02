package com.sabarno.ekart.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.Deal;
import com.sabarno.ekart.entity.HomeCategory;
import com.sabarno.ekart.repository.DealRepository;
import com.sabarno.ekart.repository.HomeCategoryRepository;
import com.sabarno.ekart.service.DealService;

@Service
public class DealServiceImpl implements DealService{

    @Autowired
    private HomeCategoryRepository homeCategoryRepository;

    @Autowired
    private DealRepository dealRepository;

    @Override
    public List<Deal> getDeals() {
        return dealRepository.findAll();
    }

    @Override
    public Deal createDeal(Deal deal) {
        HomeCategory category = homeCategoryRepository.findById(deal.getCategory().getId()).orElse(null);
        
        Deal newDeal = new Deal();
        newDeal.setCategory(category);
        newDeal.setDiscount(deal.getDiscount());
        return dealRepository.save(newDeal);
    }

    @Override
    public Deal updateDeal(UUID id, Deal deal) throws Exception {
        Deal existingDeal = dealRepository.findById(id).orElse(null);
        HomeCategory category = homeCategoryRepository.findById(deal.getCategory().getId()).orElse(null);
        
        if(existingDeal != null){
            existingDeal.setCategory(category);
            existingDeal.setDiscount(deal.getDiscount());
            return dealRepository.save(existingDeal);
        }
        throw new Exception("Deal Not Found");
    }

    @Override
    public void deleteDeal(UUID dealId) throws Exception {
        Deal deal = dealRepository.findById(dealId)
            .orElseThrow(() -> new Exception("Deal Not Found"));
        dealRepository.delete(deal);
    }

}
