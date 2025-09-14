package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller()
public class HomeController {

    @GetMapping("/")
    public String home() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/profile";
        }
        return "redirect:/login";
    }

    @GetMapping("/home")
    String homePage(Model model, @RequestParam(value = "NamePrint", required = false, defaultValue = "") String name) {

        String test = "Не пусто";

        if (name == null) {
            test = "Пусто";
        }

        model.addAttribute("name", name);
        return "home";
    }

    @PostMapping("/home")
    String toPrintText(Model model, @RequestParam(value = "NamePrint", required = false, defaultValue = "") String name) {
        model.addAttribute("name", name);
        return "home";
    }

    @GetMapping("/calc")
    String calc() {
        return "calc";
    }

}
