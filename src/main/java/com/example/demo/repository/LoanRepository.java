package com.example.demo.repository;

import com.example.demo.entity.Loan;
import com.example.demo.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, Long>, JpaSpecificationExecutor<Loan> {
    
    @Query("SELECT l FROM Loan l WHERE l.member = :member AND l.deleted = false")
    Page<Loan> findByMemberAndDeletedFalse(@Param("member") Member member, Pageable pageable);
    
    @Query("SELECT l FROM Loan l WHERE l.member = :member AND l.deleted = false AND " +
           "LOWER(l.book.title) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Loan> findByMemberAndDeletedFalseAndBookTitleContainingIgnoreCase(
            @Param("member") Member member, 
            @Param("search") String search, 
            Pageable pageable);
}


