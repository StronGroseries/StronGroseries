package com.groseries.presentation.controller;

import com.groseries.application.dto.ProductDto;
import com.groseries.application.dto.PriceHistoryDto;
import com.groseries.application.service.ProductService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    public List<ProductDto> getAllProducts() { return service.getAllProducts(); }
    public List<ProductDto> getProductsByStore(Long storeId) { return service.getProductsByStore(storeId); }
    public List<ProductDto> getRecurrentProductsByStore(Long storeId) { return service.getRecurrentProductsByStore(storeId); }
    public ProductDto getProductById(Long id) { return service.getProductById(id); }
    public ProductDto createProduct(ProductDto dto) { return service.createProduct(dto); }
    public ProductDto updateProduct(Long id, ProductDto dto) { return service.updateProduct(id, dto); }
    public void deleteProduct(Long id) { service.deleteProduct(id); }
    public void addPrice(Long productId, BigDecimal price, LocalDate effectiveDate) {
        service.addPrice(productId, price, effectiveDate);
    }
    public List<PriceHistoryDto> getPriceHistory(Long productId) { return service.getPriceHistory(productId); }
}