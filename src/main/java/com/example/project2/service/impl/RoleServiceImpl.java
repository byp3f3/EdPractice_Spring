package com.example.project2.service.impl;

import com.example.project2.entity.Role;
import com.example.project2.repository.RoleRepository;
import com.example.project2.service.RoleService;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class RoleServiceImpl extends BaseServiceImpl<Role, Long, RoleRepository> implements RoleService {

    public RoleServiceImpl(RoleRepository repository) {
        super(repository);
    }

    @Override
    public Optional<Role> findByName(String name) {
        return repository.findByName(name);
    }
}