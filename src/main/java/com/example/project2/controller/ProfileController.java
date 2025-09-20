package com.example.project2.controller;

import com.example.project2.dto.UserProfileDto;
import com.example.project2.entity.User;
import com.example.project2.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String profile(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                model.addAttribute("user", user);
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", "ROLE_" + user.getRole().getName().toUpperCase());
                return "profile/index";
            }
        }
        return "redirect:/login";
    }
    
    @GetMapping("/edit")
    public String editProfileForm(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                UserProfileDto userProfileDto = new UserProfileDto(user.getEmail(), user.getFirstName(), user.getLastName());
                model.addAttribute("userProfileDto", userProfileDto);
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", "ROLE_" + user.getRole().getName().toUpperCase());
                return "profile/edit";
            }
        }
        return "redirect:/login";
    }
    
    @PostMapping("/edit")
    public String updateProfile(Authentication authentication, UserProfileDto userProfileDto, RedirectAttributes redirectAttributes) {
        if (authentication != null && authentication.isAuthenticated()) {
            String currentEmail = authentication.getName();
            boolean emailChanged = !currentEmail.equals(userProfileDto.getEmail());
            
            try {
                // Update user profile
                userService.updateUserProfile(currentEmail, userProfileDto);
                
                // Add success message
                redirectAttributes.addFlashAttribute("message", "Профиль успешно обновлен");
                
                // If email was changed, log the user out and redirect to login
                if (emailChanged) {
                    // Add a message to inform the user to log in with new email
                    redirectAttributes.addFlashAttribute("message", 
                        "Профиль успешно обновлен. Пожалуйста, войдите с новым email: " + userProfileDto.getEmail());
                    
                    return "redirect:/login";
                }
                
                return "redirect:/profile";
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("error", e.getMessage());
                return "redirect:/profile/edit";
            }
        }
        return "redirect:/login";
    }
}