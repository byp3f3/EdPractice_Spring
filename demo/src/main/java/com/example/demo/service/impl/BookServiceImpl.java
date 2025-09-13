package com.example.demo.service.impl;

import com.example.demo.entity.Book;
import com.example.demo.repository.BookRepository;
import com.example.demo.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public Book create(Book book) {
        book.setId(null);
        book.setDeleted(false);
        return bookRepository.save(book);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Book> getById(Long id) {
        return bookRepository.findById(id).filter(b -> Boolean.FALSE.equals(b.getDeleted()));
    }

    @Override
    public Book update(Long id, Book book) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));
        if (Boolean.TRUE.equals(existing.getDeleted())) {
            throw new IllegalStateException("Book is deleted");
        }
        existing.setTitle(book.getTitle());
        existing.setIsbn(book.getIsbn());
        existing.setPublicationYear(book.getPublicationYear());
        existing.setAvailableQuantity(book.getAvailableQuantity());
        existing.setDescription(book.getDescription());
        existing.setPublisher(book.getPublisher());
        existing.setAuthors(book.getAuthors());
        existing.setGenres(book.getGenres());
        return bookRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Book> list(String q, Long authorId, Long genreId, Long publisherId, Integer yearFrom, Integer yearTo,
                           String sort, String direction, Pageable pageable) {

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortBy);
        
        Specification<Book> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("isbn")), like)
                ));
            }
            if (publisherId != null) {
                predicates.add(cb.equal(root.get("publisher").get("id"), publisherId));
            }
            if (authorId != null) {
                Join<Object, Object> a = root.join("authors");
                predicates.add(cb.equal(a.get("id"), authorId));
            }
            if (genreId != null) {
                Join<Object, Object> g = root.join("genres");
                predicates.add(cb.equal(g.get("id"), genreId));
            }
            if (yearFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("publicationYear"), yearFrom));
            }
            if (yearTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("publicationYear"), yearTo));
            }
            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return bookRepository.findAll(spec, sortedPageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> dropdown() {
        return bookRepository.findAll().stream()
                .filter(b -> Boolean.FALSE.equals(b.getDeleted()))
                .collect(Collectors.toList());
    }

    @Override
    public void softDelete(Long id) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));
        existing.setDeleted(true);
        bookRepository.save(existing);
    }

    @Override
    public void hardDelete(Long id) {
        bookRepository.deleteById(id);
    }
}


