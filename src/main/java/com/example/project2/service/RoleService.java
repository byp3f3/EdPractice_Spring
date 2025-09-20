package com.example.project2.service;

import com.example.project2.entity.Role;
import java.util.Optional;

public interface RoleService extends BaseService<Role, Long> {
    Optional<Role> findByName(String name);
}