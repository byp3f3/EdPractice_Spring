package com.example.project2.controller;

import com.example.project2.model.OperationModel;
import com.example.project2.service.OperationService;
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
@RequestMapping("/v1/api/operation")
@Tag(name = "API операций", description = "Операции над финансовыми операциями")
public class OperationApiController {

    @Qualifier("operationServiceImpl")
    @Autowired
    private OperationService operationService;

    @GetMapping
    @Operation(summary = "Получить все операции", description = "Возвращает список всех финансовых операций")
    @ApiResponse(responseCode = "200", description = "Успешная операция", 
                 content = @Content(array = @ArraySchema(schema = @Schema(implementation = OperationModel.class))))
    public List<OperationModel> getAllOperations() {
        return operationService.findAllOperations();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить операцию по ID", description = "Возвращает финансовую операцию по её ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Операция найдена", 
                     content = @Content(schema = @Schema(implementation = OperationModel.class))),
        @ApiResponse(responseCode = "404", description = "Операция не найдена")
    })
    public OperationModel getOperationById(@Parameter(description = "ID операции") @PathVariable Long id) {
        return operationService.findOperationById(id).orElse(null);
    }

    @PostMapping
    @Operation(summary = "Создать операцию", description = "Создает новую финансовую операцию")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Операция успешно создана", 
                     content = @Content(schema = @Schema(implementation = OperationModel.class))),
        @ApiResponse(responseCode = "400", description = "Некорректные данные операции")
    })
    public OperationModel createOperation(@RequestBody OperationModel operation) {
        return operationService.createOperation(operation);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить операцию", description = "Обновляет существующую финансовую операцию по ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Операция успешно обновлена", 
                     content = @Content(schema = @Schema(implementation = OperationModel.class))),
        @ApiResponse(responseCode = "404", description = "Операция не найдена"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные операции")
    })
    public OperationModel updateOperation(@Parameter(description = "ID операции для обновления") @PathVariable Long id, @RequestBody OperationModel operation) {
        operation.setId(id);
        return operationService.updateOperation(operation);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить операцию", description = "Удаляет финансовую операцию по ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Операция успешно удалена"),
        @ApiResponse(responseCode = "404", description = "Операция не найдена")
    })
    public void deleteOperation(@Parameter(description = "ID операции для удаления") @PathVariable Long id) {
        operationService.deleteOperation(id);
    }
}