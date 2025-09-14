package com.example.demo.controller;

import com.example.demo.entity.Loan;
import com.example.demo.entity.Member;
import com.example.demo.repository.LoanRepository;
import com.example.demo.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

@Controller
public class AuthController {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("title", "Вход в систему");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("member", new Member());
        model.addAttribute("title", "Регистрация");
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute Member member, 
                          BindingResult bindingResult, 
                          RedirectAttributes redirectAttributes,
                          Model model) {
        
        model.addAttribute("title", "Регистрация");
        

        if (memberRepository.existsByUsername(member.getUsername())) {
            bindingResult.rejectValue("username", "error.member", "Пользователь с таким именем уже существует");
        }
        
        if (memberRepository.existsByEmail(member.getEmail())) {
            bindingResult.rejectValue("email", "error.member", "Пользователь с таким email уже существует");
        }
        
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        

        member.setPassword(passwordEncoder.encode(member.getPassword()));
        member.setRole(Member.Role.USER); // По умолчанию обычный пользователь
        member.setEnabled(true);
        member.setDeleted(false);
        
        memberRepository.save(member);
        
        redirectAttributes.addFlashAttribute("successMessage", "Регистрация прошла успешно! " +
                "Теперь вы можете войти в систему.");
        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String profile(Model model,
                         @RequestParam(value = "search", required = false) String search,
                         @RequestParam(value = "sort", required = false, defaultValue = "loanDate") String sort,
                         @RequestParam(value = "direction", required = false, defaultValue = "desc") String direction,
                         @RequestParam(value = "page", required = false, defaultValue = "0") int page) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Member member = (Member) auth.getPrincipal();
        

        Sort sortObj = Sort.by(Sort.Direction.fromString(direction), sort);
        Pageable pageable = PageRequest.of(page, 10, sortObj);
        

        Page<Loan> userLoans;
        if (search != null && !search.trim().isEmpty()) {
            userLoans = loanRepository.findByMemberAndDeletedFalseAndBookTitleContainingIgnoreCase(
                    member, search.trim(), pageable);
        } else {
            userLoans = loanRepository.findByMemberAndDeletedFalse(member, pageable);
        }
        
        model.addAttribute("member", member);
        model.addAttribute("title", "Профиль пользователя");
        model.addAttribute("userLoans", userLoans);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        
        return "auth/profile";
    }
}