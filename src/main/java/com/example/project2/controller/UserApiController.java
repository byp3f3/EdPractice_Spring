package com.example.project2.controller;

import com.example.project2.model.UserModel;
import com.example.project2.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/api/user")
@Tag(name = "API пользователей", description = "Операции над пользователями")
public class UserApiController {

    @Qualifier("userServiceImpl")
    @Autowired
    private UserService userService;

    @GetMapping
    @Operation(summary = "Получить всех пользователей", description = "Возвращает список всех пользователей")
    @ApiResponse(responseCode = "200", description = "Успешная операция", 
                 content = @Content(array = @ArraySchema(schema = @Schema(implementation = UserModel.class))))
    public List<UserModel> getAllUsers() {
        return userService.findAllUsers();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID", description = "Возвращает пользователя по его ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пользователь найден", 
                     content = @Content(schema = @Schema(implementation = UserModel.class))),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public UserModel getUserById(@Parameter(description = "ID пользователя") @PathVariable Long id) {
        return userService.findUserById(id).orElse(null);
    }

    @PostMapping
    @Operation(summary = "Создать пользователя", description = "Создает нового пользователя")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пользователь успешно создан", 
                     content = @Content(schema = @Schema(implementation = UserModel.class))),
        @ApiResponse(responseCode = "400", description = "Некорректные данные пользователя")
    })
    public UserModel createUser(@RequestBody UserModel user) {
        return userService.createUser(user);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить пользователя", description = "Обновляет существующего пользователя по ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пользователь успешно обновлен", 
                     content = @Content(schema = @Schema(implementation = UserModel.class))),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные пользователя")
    })
    public UserModel updateUser(@Parameter(description = "ID пользователя для обновления") @PathVariable Long id, @RequestBody UserModel user) {
        user.setId(id);
        return userService.updateUser(user);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя", description = "Удаляет пользователя по ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Пользователь успешно удален"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public void deleteUser(@Parameter(description = "ID пользователя для удаления") @PathVariable Long id) {
        userService.deleteUser(id);
    }
}