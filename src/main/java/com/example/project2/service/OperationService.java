package com.example.project2.service;

import com.example.project2.model.OperationModel;

import java.util.List;
import java.util.Optional;

public interface OperationService {
    List<OperationModel> findAllOperations();
    Optional<OperationModel> findOperationById(Long id);
    OperationModel createOperation(OperationModel operation);
    OperationModel updateOperation(OperationModel operation);
    void deleteOperation(Long id);
}