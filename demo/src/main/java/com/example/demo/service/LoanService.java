package com.example.demo.service;

import com.example.demo.entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface LoanService {
    Loan create(Loan loan);
    Optional<Loan> getById(Long id);
    Loan update(Long id, Loan loan);
    Page<Loan> list(String ignoredStatus, Long memberId, Long bookId, String loanFrom, String loanTo, String dueFrom, String dueTo, String sort, String direction, Pageable pageable);
    List<Loan> dropdown();
    Loan returnLoan(Long id);
    void softDelete(Long id);
    void hardDelete(Long id);
}


