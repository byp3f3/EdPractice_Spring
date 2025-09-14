package com.example.demo.service.impl;

import com.example.demo.entity.Author;
import com.example.demo.repository.AuthorRepository;
import com.example.demo.service.AuthorService;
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
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorServiceImpl(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Override
    public Author create(Author author) {
        author.setId(null);
        author.setDeleted(false);
        return authorRepository.save(author);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Author> getById(Long id) {
        return authorRepository.findById(id).filter(a -> Boolean.FALSE.equals(a.getDeleted()));
    }

    @Override
    public Author update(Long id, Author author) {
        Author existing = authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found: " + id));
        if (Boolean.TRUE.equals(existing.getDeleted())) {
            throw new IllegalStateException("Author is deleted");
        }
        existing.setFirstName(author.getFirstName());
        existing.setLastName(author.getLastName());
        existing.setBio(author.getBio());
        return authorRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Author> list(String q, String sort, String direction, Pageable pageable) {
        // Apply sorting to the pageable
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortBy);
        
        Specification<Author> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), like),
                        cb.like(cb.lower(root.get("lastName")), like)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return authorRepository.findAll(spec, sortedPageable);
    }

    @Override
    public void softDelete(Long id) {
        Author existing = authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found: " + id));
        existing.setDeleted(true);
        authorRepository.save(existing);
    }

    @Override
    public void hardDelete(Long id) {
        authorRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Author> dropdown() {
        return authorRepository.findAll().stream()
                .filter(a -> Boolean.FALSE.equals(a.getDeleted()))
                .collect(Collectors.toList());
    }
}


