package com.koda.kodaticket.category.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.category.models.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}