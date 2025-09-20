package com.example.project2.controller.admin;

import com.example.project2.entity.Role;
import com.example.project2.entity.User;
import com.example.project2.service.OrderService;
import com.example.project2.service.RoleService;
import com.example.project2.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;
    private final OrderService orderService;

    public AdminController(UserService userService, RoleService roleService, OrderService orderService) {
        this.userService = userService;
        this.roleService = roleService;
        this.orderService = orderService;
    }

    @GetMapping("/users")
    public String listUsers(Model model, Authentication authentication, 
                           @RequestParam(required = false) String search) {
        try {
            List<User> users;
            if (search != null && !search.isEmpty()) {
                // Filter users by email or name
                List<User> allUsers = userService.findAll();
                users = allUsers.stream()
                        .filter(user -> user.getEmail().toLowerCase().contains(search.toLowerCase()) ||
                                       (user.getFirstName() != null && user.getFirstName().toLowerCase().contains(search.toLowerCase())) ||
                                       (user.getLastName() != null && user.getLastName().toLowerCase().contains(search.toLowerCase())))
                        .collect(Collectors.toList());
            } else {
                users = userService.findAll();
            }
            
            List<Role> roles = roleService.findAll();
            model.addAttribute("users", users);
            model.addAttribute("roles", roles);
            model.addAttribute("searchQuery", search);
            
            // Add current user email to model to check in template
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("current_user_email", authentication.getName());
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при загрузке пользователей: " + e.getMessage());
        }
        return "admin/users/list";
    }

    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable Long id, @RequestParam Long roleId, 
                                Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            // Check if the user is trying to change their own role
            if (authentication != null && authentication.isAuthenticated()) {
                String currentEmail = authentication.getName();
                Optional<User> userOpt = userService.findById(id);
                
                if (userOpt.isPresent() && userOpt.get().getEmail().equals(currentEmail)) {
                    redirectAttributes.addFlashAttribute("error", "Вы не можете изменить свою собственную роль");
                    return "redirect:/admin/users";
                }
            }
            
            userService.updateUserRole(id, roleId);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении роли: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            // Check if the user is trying to delete themselves
            if (authentication != null && authentication.isAuthenticated()) {
                String currentEmail = authentication.getName();
                Optional<User> userOpt = userService.findById(id);
                
                if (userOpt.isPresent() && userOpt.get().getEmail().equals(currentEmail)) {
                    redirectAttributes.addFlashAttribute("error", "Вы не можете удалить самого себя");
                    return "redirect:/admin/users";
                }
            }
            
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("message", "Пользователь успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении пользователя: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        try {
            // Add analytics data here
            long totalUsers = userService.countAllUsers();
            long totalOrders = orderService.count();
            double totalRevenue = orderService.getTotalRevenue();
            
            model.addAttribute("userCount", totalUsers);
            model.addAttribute("orderCount", totalOrders);
            model.addAttribute("totalRevenue", totalRevenue);
            model.addAttribute("productCount", 0); // This should be implemented
            
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при загрузке аналитики: " + e.getMessage());
        }
        
        return "admin/dashboard";
    }
}