package com.example.demo.service;

import com.example.demo.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BookService {
    Book create(Book book);
    Optional<Book> getById(Long id);
    Book update(Long id, Book book);
    Page<Book> list(String q, Long authorId, Long genreId, Long publisherId,
                    Integer yearFrom, Integer yearTo, String sort,
                    String direction, Pageable pageable);
    List<Book> dropdown();
    void softDelete(Long id);
    void hardDelete(Long id);
}


