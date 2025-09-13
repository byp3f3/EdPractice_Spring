package com.example.demo.service;

import com.example.demo.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MemberService {
    Member create(Member member);
    Optional<Member> getById(Long id);
    Member update(Long id, Member member);
    Page<Member> list(String q, String birthFrom, String birthTo, String sort, String direction, Pageable pageable);
    List<Member> dropdown();
    void softDelete(Long id);
    void hardDelete(Long id);
}


