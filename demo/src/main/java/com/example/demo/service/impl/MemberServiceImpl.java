package com.example.demo.service.impl;

import com.example.demo.entity.Member;
import com.example.demo.repository.MemberRepository;
import com.example.demo.service.MemberService;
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
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;

    public MemberServiceImpl(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Override
    public Member create(Member member) {
        member.setId(null);
        member.setDeleted(false);
        return memberRepository.save(member);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Member> getById(Long id) {
        return memberRepository.findById(id).filter(m -> Boolean.FALSE.equals(m.getDeleted()));
    }

    @Override
    public Member update(Long id, Member member) {
        Member existing = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + id));
        if (Boolean.TRUE.equals(existing.getDeleted())) {
            throw new IllegalStateException("Member is deleted");
        }
        existing.setFirstName(member.getFirstName());
        existing.setLastName(member.getLastName());
        existing.setEmail(member.getEmail());
        existing.setPhone(member.getPhone());
        existing.setBirthDate(member.getBirthDate());
        return memberRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Member> list(String q, String birthFrom, String birthTo, String sort, String direction, Pageable pageable) {
        // Apply sorting to the pageable
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortBy);
        
        Specification<Member> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("lastName")), like),
                        cb.like(cb.lower(root.get("email")), like)
                ));
            }
            if (birthFrom != null && !birthFrom.isBlank()) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("birthDate"), java.time.LocalDate.parse(birthFrom)));
            }
            if (birthTo != null && !birthTo.isBlank()) {
                predicates.add(cb.lessThanOrEqualTo(root.get("birthDate"), java.time.LocalDate.parse(birthTo)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return memberRepository.findAll(spec, sortedPageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Member> dropdown() {
        return memberRepository.findAll().stream()
                .filter(m -> Boolean.FALSE.equals(m.getDeleted()))
                .collect(Collectors.toList());
    }

    @Override
    public void softDelete(Long id) {
        Member existing = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + id));
        existing.setDeleted(true);
        memberRepository.save(existing);
    }

    @Override
    public void hardDelete(Long id) {
        memberRepository.deleteById(id);
    }
}


