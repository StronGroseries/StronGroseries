package com.groseries.domain.repository;

import com.groseries.domain.entity.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Product> findAll();
    List<Product> findByStoreId(Long storeId);
    List<Product> findRecurrentByStoreId(Long storeId);
    Optional<Product> findById(Long id);
    Optional<Product> findByBarcode(String barcode);
    Product save(Product product);
    void deleteById(Long id);
}