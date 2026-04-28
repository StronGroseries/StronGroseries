package com.groseries.application.service;

import com.groseries.domain.repository.UnitRepository;
import com.groseries.domain.repository.ProductTypeRepository;
import com.groseries.domain.repository.CategoryRepository;

import java.util.List;

public class ConfigurationService {
    private final UnitRepository unitRepository;
    private final ProductTypeRepository productTypeRepository;
    private final CategoryRepository categoryRepository;

    public ConfigurationService(UnitRepository unitRepository, ProductTypeRepository productTypeRepository,
                               CategoryRepository categoryRepository) {
        this.unitRepository = unitRepository;
        this.productTypeRepository = productTypeRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<String> getAllUnits() { return unitRepository.findAll(); }
    public void addUnit(String name) { unitRepository.save(name); }
    public void deleteUnit(String name) { unitRepository.delete(name); }

    public List<String> getAllProductTypes() { return productTypeRepository.findAll(); }
    public void addProductType(String name) { productTypeRepository.save(name); }
    public void deleteProductType(String name) { productTypeRepository.delete(name); }

    public List<String> getAllCategories() { return categoryRepository.findAll(); }
    public void addCategory(String name) { categoryRepository.save(name); }
    public void deleteCategory(String name) { categoryRepository.delete(name); }
}