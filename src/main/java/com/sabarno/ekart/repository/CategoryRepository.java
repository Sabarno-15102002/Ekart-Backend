package com.sabarno.ekart.repository;

import java.util.UUID;
import com.sabarno.ekart.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,UUID>{
    Category findByCategoryId(String categoryId);
}
