package com.example.project2.service.impl;

import com.example.project2.dto.UserProfileDto;
import com.example.project2.entity.Role;
import com.example.project2.entity.User;
import com.example.project2.repository.RoleRepository;
import com.example.project2.repository.UserRepository;
import com.example.project2.service.UserService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl extends BaseServiceImpl<User, Long, UserRepository> implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        super(userRepository);
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User findByEmail(String email) {
        System.out.println("UserService: Finding user by email: " + email);
        return userRepository.findByEmail(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        System.out.println("UserService: Checking if user exists by email: " + email);
        boolean exists = userRepository.existsByEmail(email);
        System.out.println("UserService: User exists: " + exists);
        return exists;
    }

    @Override
    public User registerUser(String email, String password, String firstName, String lastName) {
        System.out.println("UserService: Registering user with email: " + email);
        
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        
        System.out.println("UserService: User object created with email: " + user.getEmail());
        
        // Assign default role (USER)
        System.out.println("UserService: Looking for user role");
        Optional<Role> userRoleOpt = roleRepository.findByName("user");
        if (userRoleOpt.isPresent()) {
            System.out.println("UserService: Found existing user role with ID: " + userRoleOpt.get().getId());
            user.setRole(userRoleOpt.get());
        } else {
            System.out.println("UserService: User role not found, creating new role");
            // If user role doesn't exist, create it
            Role userRole = new Role("user");
            userRole = roleRepository.save(userRole);
            System.out.println("UserService: Created new user role with ID: " + userRole.getId());
            user.setRole(userRole);
        }
        
        System.out.println("UserService: Saving user to database");
        try {
            User savedUser = userRepository.save(user);
            System.out.println("UserService: User saved successfully with ID: " + savedUser.getId());
            return savedUser;
        } catch (Exception e) {
            System.out.println("UserService: Error saving user: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmailFetchRole(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().getName().toUpperCase())
                .build();
    }

    @Override
    public long countAllUsers() {
        return userRepository.count();
    }

    @Override
    public User updateUserProfile(String email, UserProfileDto profileDto) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            user.setFirstName(profileDto.getFirstName());
            user.setLastName(profileDto.getLastName());
            user.setEmail(profileDto.getEmail());
            return userRepository.save(user);
        }
        return null;
    }

    @Override
    public void updateUserRole(Long userId, Long roleId) {
        Optional<User> userOpt = userRepository.findById(userId);
        Optional<Role> roleOpt = roleRepository.findById(roleId);
        
        if (userOpt.isPresent() && roleOpt.isPresent()) {
            User user = userOpt.get();
            user.setRole(roleOpt.get());
            userRepository.save(user);
        }
    }

    @Override
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
}