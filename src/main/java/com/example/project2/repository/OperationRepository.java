package com.example.project2.repository;

import com.example.project2.model.OperationModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationRepository extends JpaRepository<OperationModel, Long> {
}
