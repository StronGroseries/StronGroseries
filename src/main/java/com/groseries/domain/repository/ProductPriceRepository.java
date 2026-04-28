package com.groseries.domain.repository;

import com.groseries.domain.entity.ProductPrice;

import java.util.List;
import java.util.Optional;

public interface ProductPriceRepository {
    List<ProductPrice> findByProductId(Long productId);
    Optional<ProductPrice> findCurrentByProductId(Long productId);
    ProductPrice save(ProductPrice price);
    void deleteById(Long id);
}