package com.example.demo.service;

import com.example.demo.entity.Genre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface GenreService {
    Genre create(Genre genre);
    Optional<Genre> getById(Long id);
    Genre update(Long id, Genre genre);
    Page<Genre> list(String q, String sort, String direction, Pageable pageable);
    List<Genre> dropdown();
    void softDelete(Long id);
    void hardDelete(Long id);
}


