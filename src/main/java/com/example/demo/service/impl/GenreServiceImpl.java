package com.example.demo.service.impl;

import com.example.demo.entity.Genre;
import com.example.demo.repository.GenreRepository;
import com.example.demo.service.GenreService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;

    public GenreServiceImpl(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Override
    public Genre create(Genre genre) {
        genre.setId(null);
        genre.setDeleted(false);
        return genreRepository.save(genre);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Genre> getById(Long id) {
        return genreRepository.findById(id).filter(g -> Boolean.FALSE.equals(g.getDeleted()));
    }

    @Override
    public Genre update(Long id, Genre genre) {
        Genre existing = genreRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Genre not found: " + id));
        if (Boolean.TRUE.equals(existing.getDeleted())) {
            throw new IllegalStateException("Genre is deleted");
        }
        existing.setName(genre.getName());
        existing.setDescription(genre.getDescription());
        return genreRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Genre> list(String q, String sort, String direction, Pageable pageable) {
        // Apply sorting to the pageable
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortBy);
        
        Specification<Genre> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), like));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return genreRepository.findAll(spec, sortedPageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Genre> dropdown() {
        return genreRepository.findAll().stream()
                .filter(g -> Boolean.FALSE.equals(g.getDeleted()))
                .collect(Collectors.toList());
    }

    @Override
    public void softDelete(Long id) {
        Genre existing = genreRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Genre not found: " + id));
        existing.setDeleted(true);
        genreRepository.save(existing);
    }

    @Override
    public void hardDelete(Long id) {
        genreRepository.deleteById(id);
    }
}


