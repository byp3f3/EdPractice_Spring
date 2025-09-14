package com.example.demo.controller;

import com.example.demo.entity.Loan;
import com.example.demo.service.LoanService;
import com.example.demo.service.BookService;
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
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
public class LoanController {

    private final LoanService loanService;
    private final BookService bookService;
    private final MemberService memberService;
    public LoanController(LoanService loanService, BookService bookService, MemberService memberService) {
        this.loanService = loanService;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    // HTML pages under /loans
    @GetMapping("/loans")
    public String listPage(@RequestParam(value = "status", required = false) String status,
                           @RequestParam(value = "memberId", required = false) Long memberId,
                           @RequestParam(value = "bookId", required = false) Long bookId,
                           @RequestParam(value = "loanFrom", required = false) String loanFrom,
                           @RequestParam(value = "loanTo", required = false) String loanTo,
                           @RequestParam(value = "dueFrom", required = false) String dueFrom,
                           @RequestParam(value = "dueTo", required = false) String dueTo,
                           @RequestParam(value = "sort", defaultValue = "loanDate") String sort,
                           @RequestParam(value = "direction", defaultValue = "desc") String direction,
                           @RequestParam(value = "page", defaultValue = "0") int page,
                           @RequestParam(value = "size", defaultValue = "10") int size,
                           Model model) {
        Page<Loan> loans = loanService.list(status, memberId, bookId, loanFrom, loanTo, dueFrom, dueTo, sort, direction, PageRequest.of(page, size));
        model.addAttribute("title", "Выдачи");
        model.addAttribute("loans", loans);
        model.addAttribute("status", status);
        model.addAttribute("memberId", memberId);
        model.addAttribute("bookId", bookId);
        model.addAttribute("loanFrom", loanFrom);
        model.addAttribute("loanTo", loanTo);
        model.addAttribute("dueFrom", dueFrom);
        model.addAttribute("dueTo", dueTo);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("books", bookService.dropdown());
        model.addAttribute("members", memberService.dropdown());
        return "loans/list";
    }

    @GetMapping("/loans/create")
    public String createForm(Model model) {
        model.addAttribute("title", "Добавить выдачу");
        model.addAttribute("loan", new Loan());
        model.addAttribute("books", bookService.dropdown());
        model.addAttribute("members", memberService.dropdown());
        return "loans/form";
    }

    @PostMapping("/loans")
    public String create(@Valid @ModelAttribute("loan") Loan loan) {
        loanService.create(loan);
        return "redirect:/loans";
    }

    @GetMapping("/loans/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Loan loan = loanService.getById(id).orElseThrow(() -> new IllegalArgumentException("Выдача не найдена"));
        model.addAttribute("title", "Редактировать выдачу");
        model.addAttribute("loan", loan);
        model.addAttribute("books", bookService.dropdown());
        model.addAttribute("members", memberService.dropdown());
        return "loans/form";
    }

    @PostMapping("/loans/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("loan") Loan loan) {
        loanService.update(id, loan);
        return "redirect:/loans";
    }

    @PostMapping("/loans/{id}/delete")
    public String delete(@PathVariable Long id) {
        loanService.softDelete(id);
        return "redirect:/loans";
    }

    @PostMapping("/loans/{id}/return")
    public String returnLoanPage(@PathVariable Long id) {
        loanService.returnLoan(id);
        return "redirect:/loans";
    }

    // JSON API under /api/loans
    @PostMapping("/api/loans")
    @ResponseBody
    public Loan apiCreate(@Valid @RequestBody Loan loan) {
        return loanService.create(loan);
    }

    @GetMapping("/api/loans/{id}")
    @ResponseBody
    public Optional<Loan> apiGet(@PathVariable Long id) {
        return loanService.getById(id);
    }

    @PutMapping("/api/loans/{id}")
    @ResponseBody
    public Loan apiUpdate(@PathVariable Long id, @Valid @RequestBody Loan loan) {
        return loanService.update(id, loan);
    }

    @GetMapping("/api/loans")
    @ResponseBody
    public Page<Loan> apiList(@RequestParam(value = "status", required = false) String status,
                           @RequestParam(value = "memberId", required = false) Long memberId,
                           @RequestParam(value = "bookId", required = false) Long bookId,
                           @RequestParam(value = "loanFrom", required = false) String loanFrom,
                           @RequestParam(value = "loanTo", required = false) String loanTo,
                           @RequestParam(value = "dueFrom", required = false) String dueFrom,
                           @RequestParam(value = "dueTo", required = false) String dueTo,
                           @RequestParam(value = "sort", defaultValue = "loanDate") String sort,
                           @RequestParam(value = "direction", defaultValue = "desc") String direction,
                           Pageable pageable) {
        return loanService.list(status, memberId, bookId, loanFrom, loanTo, dueFrom, dueTo, sort, direction, pageable);
    }

    @GetMapping("/api/loans/dropdown")
    @ResponseBody
    public List<Loan> dropdown() {
        return loanService.dropdown();
    }

    @DeleteMapping("/api/loans/{id}")
    @ResponseBody
    public void apiSoftDelete(@PathVariable Long id) {
        loanService.softDelete(id);
    }

    @DeleteMapping("/api/loans/{id}/hard")
    @ResponseBody
    public void apiHardDelete(@PathVariable Long id) {
        loanService.hardDelete(id);
    }
}


