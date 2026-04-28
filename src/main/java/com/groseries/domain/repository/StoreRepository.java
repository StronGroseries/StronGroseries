package com.groseries.domain.repository;

import com.groseries.domain.entity.Store;

import java.util.List;
import java.util.Optional;

public interface StoreRepository {
    List<Store> findAll();
    Optional<Store> findById(Long id);
    Store save(Store store);
    void deleteById(Long id);
}