package com.example.demo.service;

import com.example.demo.entity.Publisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PublisherService {
    Publisher create(Publisher publisher);
    Optional<Publisher> getById(Long id);
    Publisher update(Long id, Publisher publisher);
    Page<Publisher> list(String q, String sort, String direction, Pageable pageable);
    List<Publisher> dropdown();
    void softDelete(Long id);
    void hardDelete(Long id);
}


