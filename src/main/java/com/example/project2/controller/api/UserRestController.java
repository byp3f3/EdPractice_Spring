package com.example.project2.controller.api;

import com.example.project2.dto.UserProfileDto;
import com.example.project2.entity.User;
import com.example.project2.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                return ResponseEntity.ok(user);
            }
        }
        return ResponseEntity.status(401).build();
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody UserProfileDto userProfileDto,
                                                           Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String currentEmail = authentication.getName();
            boolean emailChanged = !currentEmail.equals(userProfileDto.getEmail());

            try {
                // Update user profile
                userService.updateUserProfile(currentEmail, userProfileDto);

                response.put("success", true);
                response.put("message", "Профиль успешно обновлен");
                response.put("emailChanged", emailChanged);

                // If email was changed, inform the client
                if (emailChanged) {
                    response.put("newEmail", userProfileDto.getEmail());
                }

                return ResponseEntity.ok(response);
            } catch (RuntimeException e) {
                response.put("success", false);
                response.put("message", e.getMessage());
                return ResponseEntity.badRequest().body(response);
            }
        }

        response.put("success", false);
        response.put("message", "Необходимо войти в систему");
        return ResponseEntity.badRequest().body(response);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User currentUser = userService.findByEmail(email);
            if (currentUser != null && currentUser.getRole().getName().equals("admin")) {
                List<User> users = userService.findAll();
                return ResponseEntity.ok(users);
            }
        }
        return ResponseEntity.status(403).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User currentUser = userService.findByEmail(email);
            if (currentUser != null && currentUser.getRole().getName().equals("admin")) {
                return userService.findById(id)
                        .map(ResponseEntity::ok)
                        .orElse(ResponseEntity.notFound().build());
            }
        }
        return ResponseEntity.status(403).build();
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<Map<String, Object>> updateUserRole(@PathVariable Long id,
                                                            @RequestParam Long roleId,
                                                            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User currentUser = userService.findByEmail(email);
            if (currentUser != null && currentUser.getRole().getName().equals("admin")) {
                try {
                    userService.updateUserRole(id, roleId);
                    response.put("success", true);
                    response.put("message", "Роль пользователя обновлена");
                    return ResponseEntity.ok(response);
                } catch (Exception e) {
                    response.put("success", false);
                    response.put("message", "Ошибка при обновлении роли: " + e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }
            }
        }

        response.put("success", false);
        response.put("message", "Недостаточно прав");
        return ResponseEntity.badRequest().body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id,
                                                        Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User currentUser = userService.findByEmail(email);
            if (currentUser != null && currentUser.getRole().getName().equals("admin")) {
                try {
                    userService.deleteUser(id);
                    response.put("success", true);
                    response.put("message", "Пользователь удален");
                    return ResponseEntity.ok(response);
                } catch (Exception e) {
                    response.put("success", false);
                    response.put("message", "Ошибка при удалении пользователя: " + e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }
            }
        }

        response.put("success", false);
        response.put("message", "Недостаточно прав");
        return ResponseEntity.badRequest().body(response);
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getUserCount(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User currentUser = userService.findByEmail(email);
            if (currentUser != null && currentUser.getRole().getName().equals("admin")) {
                long count = userService.countAllUsers();
                response.put("count", count);
                return ResponseEntity.ok(response);
            }
        }

        response.put("success", false);
        response.put("message", "Недостаточно прав");
        return ResponseEntity.badRequest().body(response);
    }
}