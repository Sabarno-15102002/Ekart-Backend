package com.sabarno.ekart.service;

import java.util.List;
import java.util.UUID;

import com.sabarno.ekart.entity.HomeCategory;

public interface HomeCategoryService {

    HomeCategory createHomeCategory(HomeCategory category);
    List<HomeCategory> createHomeCategories(List<HomeCategory> categories);
    HomeCategory updateHomeCategory(HomeCategory category, UUID id) throws Exception;
    List<HomeCategory> getAllHomeCategories();
}
