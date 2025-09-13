package com.example.demo.service.impl;

import com.example.demo.entity.Publisher;
import com.example.demo.repository.PublisherRepository;
import com.example.demo.service.PublisherService;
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
public class PublisherServiceImpl implements PublisherService {

    private final PublisherRepository publisherRepository;

    public PublisherServiceImpl(PublisherRepository publisherRepository) {
        this.publisherRepository = publisherRepository;
    }

    @Override
    public Publisher create(Publisher publisher) {
        publisher.setId(null);
        publisher.setDeleted(false);
        return publisherRepository.save(publisher);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Publisher> getById(Long id) {
        return publisherRepository.findById(id).filter(p -> Boolean.FALSE.equals(p.getDeleted()));
    }

    @Override
    public Publisher update(Long id, Publisher publisher) {
        Publisher existing = publisherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Publisher not found: " + id));
        if (Boolean.TRUE.equals(existing.getDeleted())) {
            throw new IllegalStateException("Publisher is deleted");
        }
        existing.setName(publisher.getName());
        existing.setAddress(publisher.getAddress());
        existing.setEmail(publisher.getEmail());
        existing.setPhone(publisher.getPhone());
        return publisherRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Publisher> list(String q, String sort, String direction, Pageable pageable) {
        // Apply sorting to the pageable
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortBy);
        
        Specification<Publisher> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), like));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return publisherRepository.findAll(spec, sortedPageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Publisher> dropdown() {
        return publisherRepository.findAll().stream()
                .filter(p -> Boolean.FALSE.equals(p.getDeleted()))
                .collect(Collectors.toList());
    }

    @Override
    public void softDelete(Long id) {
        Publisher existing = publisherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Publisher not found: " + id));
        existing.setDeleted(true);
        publisherRepository.save(existing);
    }

    @Override
    public void hardDelete(Long id) {
        publisherRepository.deleteById(id);
    }
}


