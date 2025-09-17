package com.example.project2.service;

import com.example.project2.model.UserModel;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<UserModel> findAllUsers();
    Optional<UserModel> findUserById(Long id);
    UserModel createUser(UserModel user);
    UserModel updateUser(UserModel user);
    void deleteUser(Long id);
}