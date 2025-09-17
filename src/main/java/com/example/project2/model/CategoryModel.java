package com.example.project2.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Schema(description = "Модель категории")
public class CategoryModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Уникальный идентификатор категории", example = "1")
    private Long id;

    @NotBlank
    @Size(min = 2, max = 50,message = "Название категории не должно быть пустым")
    @Schema(description = "Название категории", example = "Продукты", minLength = 2, maxLength = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @Schema(description = "Тип операции", example = "INCOME", allowableValues = {"INCOME", "EXPENSE"})
    private OperationType operationType;

    public enum OperationType {
        INCOME, EXPENSE
    }

    public CategoryModel() {

    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }
    
    public String getOperationTypeDisplay() {
        switch (operationType) {
            case INCOME:
                return "Доход";
            case EXPENSE:
                return "Расход";
            default:
                return operationType.toString();
        }
    }
}