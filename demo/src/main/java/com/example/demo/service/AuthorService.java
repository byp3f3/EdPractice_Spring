package com.example.demo.service;

import com.example.demo.entity.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface AuthorService {
    Author create(Author author);
    Optional<Author> getById(Long id);
    Author update(Long id, Author author);
    Page<Author> list(String q, String sort, String direction, Pageable pageable);
    List<Author> dropdown();
    void softDelete(Long id);
    void hardDelete(Long id);
}


