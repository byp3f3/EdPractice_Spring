package com.example.demo.service.impl;

import com.example.demo.entity.Book;
import com.example.demo.entity.Loan;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.LoanRepository;
import com.example.demo.service.LoanService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public LoanServiceImpl(LoanRepository loanRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public Loan create(Loan loan) {
        loan.setId(null);
        loan.setDeleted(false);
        if (loan.getLoanDate() == null) {
            loan.setLoanDate(LocalDate.now());
        }
        Book book = bookRepository.findById(loan.getBook().getId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + loan.getBook().getId()));
        if (Boolean.TRUE.equals(book.getDeleted())) {
            throw new IllegalStateException("Book is deleted");
        }
        if (book.getAvailableQuantity() == null || book.getAvailableQuantity() <= 0) {
            throw new IllegalStateException("No available copies");
        }
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        bookRepository.save(book);
        return loanRepository.save(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Loan> getById(Long id) {
        return loanRepository.findById(id).filter(l -> Boolean.FALSE.equals(l.getDeleted()));
    }

    @Override
    public Loan update(Long id, Loan loan) {
        Loan existing = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + id));
        if (Boolean.TRUE.equals(existing.getDeleted())) {
            throw new IllegalStateException("Loan is deleted");
        }
        existing.setDueDate(loan.getDueDate());
        existing.setReturnDate(loan.getReturnDate());
        return loanRepository.save(existing);
    }

    public Loan returnLoan(Long id) {
        Loan existing = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + id));
        if (Boolean.TRUE.equals(existing.getDeleted())) {
            throw new IllegalStateException("Loan is deleted");
        }
        if (existing.getReturnDate() == null) {
            existing.setReturnDate(LocalDate.now());
        }
        // status removed
        Book book = bookRepository.findById(existing.getBook().getId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + existing.getBook().getId()));
        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        bookRepository.save(book);
        return loanRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Loan> list(String status, Long memberId, Long bookId, String loanFrom, String loanTo, String dueFrom, String dueTo, String sort, String direction, Pageable pageable) {
        // Apply sorting to the pageable
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortBy);
        
        Specification<Loan> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            // status filter removed
            if (memberId != null) {
                predicates.add(cb.equal(root.get("member").get("id"), memberId));
            }
            if (bookId != null) {
                predicates.add(cb.equal(root.get("book").get("id"), bookId));
            }
            if (loanFrom != null && !loanFrom.isBlank()) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("loanDate"), java.time.LocalDate.parse(loanFrom)));
            }
            if (loanTo != null && !loanTo.isBlank()) {
                predicates.add(cb.lessThanOrEqualTo(root.get("loanDate"), java.time.LocalDate.parse(loanTo)));
            }
            if (dueFrom != null && !dueFrom.isBlank()) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dueDate"), java.time.LocalDate.parse(dueFrom)));
            }
            if (dueTo != null && !dueTo.isBlank()) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dueDate"), java.time.LocalDate.parse(dueTo)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return loanRepository.findAll(spec, sortedPageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> dropdown() {
        return loanRepository.findAll().stream()
                .filter(l -> Boolean.FALSE.equals(l.getDeleted()))
                .collect(Collectors.toList());
    }

    @Override
    public void softDelete(Long id) {
        Loan existing = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + id));
        existing.setDeleted(true);
        loanRepository.save(existing);
    }

    @Override
    public void hardDelete(Long id) {
        loanRepository.deleteById(id);
    }
}


