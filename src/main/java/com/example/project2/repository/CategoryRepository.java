package com.example.project2.repository;

import com.example.project2.model.CategoryModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.cdi.JpaRepositoryExtension;

public interface CategoryRepository extends JpaRepository<CategoryModel, Long> {
}
