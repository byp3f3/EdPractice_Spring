package com.example.project2.controller;

import com.example.project2.dto.UserLoginDto;
import com.example.project2.dto.UserRegistrationDto;
import com.example.project2.entity.User;
import com.example.project2.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(Model model) {
        System.out.println("AuthController: Login page requested");
        model.addAttribute("userLoginDto", new UserLoginDto());
        model.addAttribute("isLoggedIn", false);
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        System.out.println("AuthController: Registration page requested");
        model.addAttribute("userRegistrationDto", new UserRegistrationDto());
        model.addAttribute("isLoggedIn", false);
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("userRegistrationDto") UserRegistrationDto userRegistrationDto,
                               BindingResult bindingResult, Model model) {
        System.out.println("AuthController: Registration attempt with email: " + userRegistrationDto.getEmail());
        
        if (bindingResult.hasErrors()) {
            System.out.println("AuthController: Validation errors: " + bindingResult.getAllErrors().size());
            for (ObjectError error : bindingResult.getAllErrors()) {
                System.out.println("AuthController: Validation error: " + error.toString());
            }
            model.addAttribute("isLoggedIn", false);
            return "register";
        }

        // Check if user already exists
        System.out.println("AuthController: Checking if user exists with email: " + userRegistrationDto.getEmail());
        if (userService.existsByEmail(userRegistrationDto.getEmail())) {
            System.out.println("AuthController: User already exists with email: " + userRegistrationDto.getEmail());
            model.addAttribute("errorMessage", "Пользователь с таким email уже существует");
            model.addAttribute("isLoggedIn", false);
            return "register";
        }

        try {
            System.out.println("AuthController: Attempting to register user: " + userRegistrationDto.getEmail());
            System.out.println("AuthController: First name: " + userRegistrationDto.getFirstName());
            System.out.println("AuthController: Last name: " + userRegistrationDto.getLastName());
            System.out.println("AuthController: Password length: " + userRegistrationDto.getPassword().length());
            
            User user = userService.registerUser(
                    userRegistrationDto.getEmail(),
                    userRegistrationDto.getPassword(),
                    userRegistrationDto.getFirstName(),
                    userRegistrationDto.getLastName()
            );
            System.out.println("AuthController: User registered successfully: " + userRegistrationDto.getEmail() + " with ID: " + user.getId());
            return "redirect:/login?success";
        } catch (Exception e) {
            System.out.println("AuthController: Error during registration: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("errorMessage", "Ошибка при регистрации: " + e.getMessage());
            model.addAttribute("isLoggedIn", false);
            return "register";
        }
    }

    @PostMapping("/logout")
    public String logout() {
        System.out.println("AuthController: Logout requested");
        return "redirect:/";
    }
}