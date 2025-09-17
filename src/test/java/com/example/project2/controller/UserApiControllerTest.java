package com.example.project2.controller;

import com.example.project2.model.UserModel;
import com.example.project2.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserApiControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserApiController userApiController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllUsers() {
        UserModel user1 = new UserModel();
        user1.setId(1L);
        user1.setUsername("user1");
        user1.setEmail("user1@example.com");

        UserModel user2 = new UserModel();
        user2.setId(2L);
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");

        List<UserModel> users = Arrays.asList(user1, user2);
        when(userService.findAllUsers()).thenReturn(users);

        List<UserModel> result = userApiController.getAllUsers();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getUsername());
        assertEquals("user2", result.get(1).getUsername());
        verify(userService, times(1)).findAllUsers();
    }

    @Test
    void getUserById() {
        UserModel user = new UserModel();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        
        when(userService.findUserById(1L)).thenReturn(Optional.of(user));

        UserModel result = userApiController.getUserById(1L);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        verify(userService, times(1)).findUserById(1L);
    }

    @Test
    void getUserById_NotFound() {
        when(userService.findUserById(1L)).thenReturn(Optional.empty());

        UserModel result = userApiController.getUserById(1L);

        assertNull(result);
        verify(userService, times(1)).findUserById(1L);
    }

    @Test
    void createUser() {
        UserModel inputUser = new UserModel();
        inputUser.setUsername("newuser");
        inputUser.setEmail("new@example.com");
        inputUser.setPassword("password");

        UserModel savedUser = new UserModel();
        savedUser.setId(1L);
        savedUser.setUsername("newuser");
        savedUser.setEmail("new@example.com");
        savedUser.setPassword("password");

        when(userService.createUser(inputUser)).thenReturn(savedUser);

        UserModel result = userApiController.createUser(inputUser);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("newuser", result.getUsername());
        verify(userService, times(1)).createUser(inputUser);
    }

    @Test
    void updateUser() {
        UserModel inputUser = new UserModel();
        inputUser.setUsername("updateduser");
        inputUser.setEmail("updated@example.com");
        inputUser.setPassword("updatedpassword");

        UserModel updatedUser = new UserModel();
        updatedUser.setId(1L);
        updatedUser.setUsername("updateduser");
        updatedUser.setEmail("updated@example.com");
        updatedUser.setPassword("updatedpassword");

        when(userService.updateUser(inputUser)).thenReturn(updatedUser);

        UserModel result = userApiController.updateUser(1L, inputUser);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("updateduser", result.getUsername());
        verify(userService, times(1)).updateUser(inputUser);
    }

    @Test
    void deleteUser() {
        userApiController.deleteUser(1L);

        verify(userService, times(1)).deleteUser(1L);
    }
}