package com.example.project2.controller.api;

import com.example.project2.dto.UserLoginDto;
import com.example.project2.dto.UserRegistrationDto;
import com.example.project2.entity.User;
import com.example.project2.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public AuthRestController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody UserLoginDto userLoginDto) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            userLoginDto.getEmail(),
                            userLoginDto.getPassword()
                    )
            );

            // Set authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get authenticated user
            User user = userService.findByEmail(userLoginDto.getEmail());

            response.put("success", true);
            response.put("message", "Успешный вход");
            response.put("user", user);
            response.put("role", user.getRole().getName());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Неверный email или пароль");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody UserRegistrationDto userRegistrationDto) {
        Map<String, Object> response = new HashMap<>();

        // Check if user already exists
        if (userService.existsByEmail(userRegistrationDto.getEmail())) {
            response.put("success", false);
            response.put("message", "Пользователь с таким email уже существует");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            User user = userService.registerUser(
                    userRegistrationDto.getEmail(),
                    userRegistrationDto.getPassword(),
                    userRegistrationDto.getFirstName(),
                    userRegistrationDto.getLastName()
            );

            response.put("success", true);
            response.put("message", "Регистрация успешна");
            response.put("userId", user.getId());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Ошибка при регистрации: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        Map<String, Object> response = new HashMap<>();

        // Clear authentication
        SecurityContextHolder.clearContext();

        response.put("success", true);
        response.put("message", "Вы успешно вышли из системы");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/check")
    public ResponseEntity<Map<String, Object>> checkAuth(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                response.put("authenticated", true);
                response.put("user", user);
                response.put("role", user.getRole().getName());
                return ResponseEntity.ok(response);
            }
        }

        response.put("authenticated", false);
        return ResponseEntity.ok(response);
    }
}