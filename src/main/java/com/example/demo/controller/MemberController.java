package com.example.demo.controller;

import com.example.demo.entity.Member;
import com.example.demo.service.MemberService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@Validated
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    // HTML pages under /members - only for ADMIN
    @GetMapping("/members")
    @PreAuthorize("hasRole('ADMIN')")
    public String listPage(@RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "birthFrom", required = false) String birthFrom,
                           @RequestParam(value = "birthTo", required = false) String birthTo,
                           @RequestParam(value = "sort", defaultValue = "lastName") String sort,
                           @RequestParam(value = "direction", defaultValue = "asc") String direction,
                           @RequestParam(value = "page", defaultValue = "0") int page,
                           @RequestParam(value = "size", defaultValue = "10") int size,
                           Model model) {
        Page<Member> members = memberService.list(q, birthFrom, birthTo, sort, direction, PageRequest.of(page, size));
        model.addAttribute("title", "Пользователи");
        model.addAttribute("members", members);
        model.addAttribute("q", q);
        model.addAttribute("birthFrom", birthFrom);
        model.addAttribute("birthTo", birthTo);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        return "members/list";
    }

    @GetMapping("/members/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createForm(Model model) {
        model.addAttribute("title", "Добавить пользователя");
        model.addAttribute("member", new Member());
        return "members/form";
    }

    @PostMapping("/members")
    @PreAuthorize("hasRole('ADMIN')")
    public String create(@Valid @ModelAttribute("member") Member member) {
        memberService.create(member);
        return "redirect:/members";
    }

    @GetMapping("/members/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        Member member = memberService.getById(id).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        model.addAttribute("title", "Редактировать пользователя");
        model.addAttribute("member", member);
        return "members/form";
    }

    @PostMapping("/members/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("member") Member member) {
        memberService.update(id, member);
        return "redirect:/members";
    }

    @PostMapping("/members/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id) {
        memberService.softDelete(id);
        return "redirect:/members";
    }

    // JSON API under /api/members
    @PostMapping("/api/members")
    @ResponseBody
    public Member apiCreate(@Valid @RequestBody Member member) {
        return memberService.create(member);
    }

    @GetMapping("/api/members/{id}")
    @ResponseBody
    public Optional<Member> apiGet(@PathVariable Long id) {
        return memberService.getById(id);
    }

    @PutMapping("/api/members/{id}")
    @ResponseBody
    public Member apiUpdate(@PathVariable Long id, @Valid @RequestBody Member member) {
        return memberService.update(id, member);
    }

    @GetMapping("/api/members")
    @ResponseBody
    public Page<Member> apiList(@RequestParam(value = "q", required = false) String q,
                             @RequestParam(value = "birthFrom", required = false) String birthFrom,
                             @RequestParam(value = "birthTo", required = false) String birthTo,
                             @RequestParam(value = "sort", defaultValue = "lastName") String sort,
                             @RequestParam(value = "direction", defaultValue = "asc") String direction,
                             Pageable pageable) {
        return memberService.list(q, birthFrom, birthTo, sort, direction, pageable);
    }

    @GetMapping("/api/members/dropdown")
    @ResponseBody
    public List<Member> dropdown() {
        return memberService.dropdown();
    }

    @DeleteMapping("/api/members/{id}")
    @ResponseBody
    public void apiSoftDelete(@PathVariable Long id) {
        memberService.softDelete(id);
    }

    @DeleteMapping("/api/members/{id}/hard")
    @ResponseBody
    public void apiHardDelete(@PathVariable Long id) {
        memberService.hardDelete(id);
    }
}


