package com.example.project2.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Schema(description = "Модель пользователя")
public class UserModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Уникальный идентификатор пользователя", example = "1")
    private Long id;

    @NotBlank
    @Size(min = 2, max = 50,message = "Имя не должно быть пустым")
    @Schema(description = "Имя пользователя", example = "ivan_ivanov", minLength = 2, maxLength = 50)
    private String username;


    @Size(max = 100)
    @Column(name = "email", nullable = false, length = 100, unique = true)
    @Email(message = "Некорректный email")
    @NotBlank(message = "Email не должен быть пустым")
    @Schema(description = "Электронная почта пользователя", example = "ivan@example.com", maxLength = 100)
    private String email;

    @NotBlank
    @Size(min = 8, max = 255)
    @Pattern(regexp = "(?=^.{8,}$)((?=.*\\d)|(?=.*\\W+))(?![.\n])(?=.*[A-Z])(?=.*[a-z]).*$",
            message = "Пароль должен содержать минимум 8 символов, включая цифру, строчную и заглавную буквы, " +
                    "специальный символ")
    @Column(name = "password", nullable = false)
    @Schema(description = "Пароль пользователя (минимум 8 символов, включая цифру, строчную и заглавную буквы, " +
            "специальный символ)",
           example = "Password123!", minLength = 8, maxLength = 255)
    private String password;

    public UserModel() {

    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}