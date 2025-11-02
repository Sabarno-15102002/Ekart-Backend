package com.sabarno.ekart.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.HomeCategory;
import com.sabarno.ekart.repository.HomeCategoryRepository;
import com.sabarno.ekart.service.HomeCategoryService;

@Service
public class HomeCategoryServiceImpl implements HomeCategoryService{

    @Autowired
    private HomeCategoryRepository homeCategoryRepository;

    @Override
    public HomeCategory createHomeCategory(HomeCategory category) {
        return homeCategoryRepository.save(category);
    }

    @Override
    public List<HomeCategory> createHomeCategories(List<HomeCategory> categories) {
        List<HomeCategory> allCategories = getAllHomeCategories();
        if(allCategories.isEmpty()){
            homeCategoryRepository.saveAll(categories);
        }
        return allCategories;
    }

    @Override
    public HomeCategory updateHomeCategory(HomeCategory category, UUID id) throws Exception {
        HomeCategory existingCategory = homeCategoryRepository.findById(id).orElseThrow(() -> new Exception("Category Not Found"));

        if(category.getImage() != null) existingCategory.setImage(category.getImage());
        if(category.getCategoryId() != null) existingCategory.setCategoryId(category.getCategoryId());
        return homeCategoryRepository.save(existingCategory);
    }

    @Override
    public List<HomeCategory> getAllHomeCategories() {
        return homeCategoryRepository.findAll();
    }

}
