package com.example.project2.controller;

import com.example.project2.model.UserModel;
import com.example.project2.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class UserController {

    @Qualifier("userServiceImpl")
    @Autowired
    private UserService userService;

    @GetMapping("/users")
    public String getAllUsers(Model model) {
        List<UserModel> users = userService.findAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("user", new UserModel());
        return "users";
    }

    @PostMapping("/users")
    public String addUser(@Valid @ModelAttribute UserModel user, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors: " + bindingResult.getAllErrors());
            List<UserModel> users = userService.findAllUsers();
            model.addAttribute("users", users);
            model.addAttribute("user", user);
            return "users";
        }
        userService.createUser(user);
        return "redirect:/users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        UserModel user = userService.findUserById(id).orElse(null);
        model.addAttribute("user", user);
        return "editUser";
    }

    @PostMapping("/users/update")
    public String updateUser(@Valid @ModelAttribute UserModel user, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors: " + bindingResult.getAllErrors());
            model.addAttribute("user", user);
            return "editUser";
        }
        userService.updateUser(user);
        return "redirect:/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/users";
    }
}