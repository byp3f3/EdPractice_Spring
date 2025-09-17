package com.example.project2.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Schema(description = "Модель финансовой операции")
public class OperationModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Уникальный идентификатор операции", example = "1")
    private Long id;

    @NotNull(message = "Сумма не может быть пустой")
    @DecimalMin(value = "0.0", inclusive = true, message = "Сумма не может быть отрицательной")
    @Column(precision = 10, scale = 2)
    @Schema(description = "Сумма операции", example = "1000.50", minimum = "0")
    private BigDecimal amount;

    @NotNull(message = "Дата не может быть пустой")
    @Schema(description = "Дата операции", example = "2025-09-17")
    private LocalDate date;

    @Size(max = 255, message = "Описание не должно превышать 255 символов")
    @Schema(description = "Описание операции", example = "Покупка продуктов", maxLength = 255)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "Пользователь должен быть указан")
    @Schema(description = "Пользователь, связанный с операцией")
    private UserModel user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @NotNull(message = "Категория должна быть указана")
    @Schema(description = "Категория, связанная с операцией")
    private CategoryModel category;

    public OperationModel() {}

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UserModel getUser() {
        return user;
    }

    public void setUser(UserModel user) {
        this.user = user;
    }

    public CategoryModel getCategory() {
        return category;
    }

    public void setCategory(CategoryModel category) {
        this.category = category;
    }

}