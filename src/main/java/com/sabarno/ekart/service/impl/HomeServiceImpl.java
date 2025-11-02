package com.sabarno.ekart.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.Deal;
import com.sabarno.ekart.entity.Home;
import com.sabarno.ekart.entity.HomeCategory;
import com.sabarno.ekart.repository.DealRepository;
import com.sabarno.ekart.service.HomeService;
import com.sabarno.ekart.utility.HomeCategorySection;

@Service
public class HomeServiceImpl implements HomeService{

    @Autowired
    private DealRepository dealRepository;

    @Override
    public Home createHomePageData(List<HomeCategory> allCategories) {
        List<HomeCategory> gridCategories = allCategories.stream().filter(
            category -> category.getSection() == HomeCategorySection.GRID            
        ).collect(Collectors.toList());

        List<HomeCategory> electricCategories = allCategories.stream().filter(
            category -> category.getSection() == HomeCategorySection.ELECTRIC_CATEGORIES            
        ).collect(Collectors.toList());

        List<HomeCategory> dealCategories = allCategories.stream().filter(
            category -> category.getSection() == HomeCategorySection.DEALS            
        ).collect(Collectors.toList());

        List<HomeCategory> shopByCategories = allCategories.stream().filter(
            category -> category.getSection() == HomeCategorySection.SHOP_BY_CATEGORIES            
        ).collect(Collectors.toList());

        List<Deal> createdDeals = new ArrayList<>();

        if(dealRepository.findAll().isEmpty()){
            List<Deal> deals = allCategories.stream()
            .filter(
                category -> category.getSection() == HomeCategorySection.DEALS
            )
            .map(category -> new Deal(null,10,category))
            .collect(Collectors.toList());

            createdDeals = dealRepository.saveAll(deals);
        }
        else createdDeals = dealRepository.findAll();


        Home home = new Home();
        home.setGrid(gridCategories);
        home.setShopByCategories(shopByCategories);
        home.setElectricCategories(electricCategories);
        home.setDealCategories(dealCategories);
        home.setDeals(createdDeals);
        return home;
    }

}
