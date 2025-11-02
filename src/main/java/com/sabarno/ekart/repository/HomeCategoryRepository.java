package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.HomeCategory;

public interface HomeCategoryRepository extends JpaRepository<HomeCategory, UUID>{

}
