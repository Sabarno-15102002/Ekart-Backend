package com.sabarno.ekart.service;

import java.util.List;

import com.sabarno.ekart.entity.Home;
import com.sabarno.ekart.entity.HomeCategory;

public interface HomeService {
    public Home createHomePageData(List<HomeCategory> allCategories);
}
