package com.example.project2.config;

import com.example.project2.entity.Role;
import com.example.project2.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Create default roles if they don't exist
        if (roleRepository.findByName("admin").isEmpty()) {
            roleRepository.save(new Role("admin"));
        }
        
        if (roleRepository.findByName("manager").isEmpty()) {
            roleRepository.save(new Role("manager"));
        }
        
        if (roleRepository.findByName("user").isEmpty()) {
            roleRepository.save(new Role("user"));
        }
    }
}