package com.example.project2.service;

import com.example.project2.model.OperationModel;
import com.example.project2.repository.OperationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OperationServiceImpl implements OperationService {

    private final OperationRepository operationRepository;

    @Autowired
    public OperationServiceImpl(OperationRepository operationRepository) {
        this.operationRepository = operationRepository;
    }

    @Override
    public List<OperationModel> findAllOperations() {
        return operationRepository.findAll();
    }

    @Override
    public Optional<OperationModel> findOperationById(Long id) {
        return operationRepository.findById(id);
    }

    @Override
    public OperationModel createOperation(OperationModel operation) {
        return operationRepository.save(operation);
    }

    @Override
    public OperationModel updateOperation(OperationModel operation) {
        return operationRepository.save(operation);
    }

    @Override
    public void deleteOperation(Long id) {
        operationRepository.deleteById(id);
    }
}
