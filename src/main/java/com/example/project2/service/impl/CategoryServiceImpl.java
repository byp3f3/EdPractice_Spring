package com.example.project2.service.impl;

import com.example.project2.entity.Category;
import com.example.project2.repository.CategoryRepository;
import com.example.project2.service.CategoryService;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class CategoryServiceImpl extends BaseServiceImpl<Category, Long, CategoryRepository> implements CategoryService {

    public CategoryServiceImpl(CategoryRepository repository) {
        super(repository);
    }

    @Override
    public Optional<Category> findByName(String name) {
        return repository.findByName(name);
    }
}