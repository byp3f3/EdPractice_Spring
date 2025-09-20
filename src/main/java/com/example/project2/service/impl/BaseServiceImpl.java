package com.example.project2.service.impl;

import com.example.project2.repository.BaseRepository;
import com.example.project2.service.BaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import java.io.Serializable;
import java.util.List;
import java.util.Optional;

public abstract class BaseServiceImpl<T, ID extends Serializable, R extends BaseRepository<T, ID>> implements BaseService<T, ID> {
    
    protected final R repository;

    public BaseServiceImpl(R repository) {
        this.repository = repository;
    }

    @Override
    public List<T> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<T> findById(ID id) {
        return repository.findById(id);
    }

    @Override
    public T save(T entity) {
        return repository.save(entity);
    }
    @Override
    public void deleteById(ID id) {
        repository.deleteById(id);
    }

    @Override
    public long count() {
        return repository.count();
    }
}