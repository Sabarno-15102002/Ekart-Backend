package com.sabarno.ekart.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Home;
import com.sabarno.ekart.entity.HomeCategory;
import com.sabarno.ekart.service.HomeCategoryService;
import com.sabarno.ekart.service.HomeService;

@RestController
public class HomeCategoryController {

    @Autowired
    private HomeCategoryService homeCategoryService;

    @Autowired
    private HomeService homeService;


    @PostMapping("/home/categories")
    public ResponseEntity<Home> createdHomeCategories(
        @RequestBody List<HomeCategory> homeCategories
    ){
        List<HomeCategory> categories = homeCategoryService.createHomeCategories(homeCategories);
        Home home = homeService.createHomePageData(categories);
        return new ResponseEntity<>(home, HttpStatus.CREATED);
    }

    @GetMapping("/admin/home-category")
    public ResponseEntity<List<HomeCategory>> getHomeCategory(){
        List<HomeCategory> categories = homeCategoryService.getAllHomeCategories();
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    @PatchMapping("/home-category/{id}")
    public ResponseEntity<HomeCategory> updateHomeCategory(
        @PathVariable UUID id,
        @RequestBody HomeCategory homeCategory
    ) throws Exception{
        HomeCategory updatedCategory = homeCategoryService.updateHomeCategory(homeCategory, id);
        return new ResponseEntity<>(updatedCategory, HttpStatus.ACCEPTED);
    }
}
