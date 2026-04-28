package com.groseries.application.mapper;

import com.groseries.application.dto.ProductDto;
import com.groseries.domain.entity.Product;

import java.math.BigDecimal;

public class ProductMapper {

    public static ProductDto toDto(Product entity, String storeName, BigDecimal currentPrice) {
        return new ProductDto(
            entity.getId(),
            entity.getStoreId(),
            storeName,
            entity.getName(),
            entity.getBarcode(),
            entity.getUnit(),
            entity.getProductType(),
            entity.getCategory(),
            currentPrice
        );
    }

    public static Product toEntity(ProductDto dto) {
        Product entity = new Product();
        if (dto.id() != null) entity.setId(dto.id());
        entity.setStoreId(dto.storeId());
        entity.setName(dto.name());
        entity.setBarcode(dto.barcode());
        entity.setUnit(dto.unit());
        entity.setProductType(dto.productType());
        entity.setCategory(dto.category());
        return entity;
    }
}