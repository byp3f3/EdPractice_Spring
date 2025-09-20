package com.example.project2.service;

import com.example.project2.dto.UserProfileDto;
import com.example.project2.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends BaseService<User, Long>, UserDetailsService {
    User findByEmail(String email);
    boolean existsByEmail(String email);
    User registerUser(String email, String password, String firstName, String lastName);
    long countAllUsers();
    User updateUserProfile(String email, UserProfileDto profileDto);
    void updateUserRole(Long userId, Long roleId);
    void deleteUser(Long userId);
}