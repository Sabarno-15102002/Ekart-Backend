package com.sabarno.ekart.service;

import java.util.List;
import java.util.UUID;

import com.sabarno.ekart.entity.Deal;

public interface DealService {

    List<Deal> getDeals();
    Deal createDeal(Deal deal);
    Deal updateDeal(UUID id, Deal deal) throws Exception;
    void deleteDeal(UUID dealId) throws Exception;
}
