package com.groseries.presentation.controller;

import com.groseries.application.service.ConfigurationService;

import java.util.List;

public class ConfigurationController {
    private final ConfigurationService service;

    public ConfigurationController(ConfigurationService service) {
        this.service = service;
    }

    public List<String> getAllUnits() { return service.getAllUnits(); }
    public void addUnit(String name) { service.addUnit(name); }
    public void deleteUnit(String name) { service.deleteUnit(name); }

    public List<String> getAllProductTypes() { return service.getAllProductTypes(); }
    public void addProductType(String name) { service.addProductType(name); }
    public void deleteProductType(String name) { service.deleteProductType(name); }

    public List<String> getAllCategories() { return service.getAllCategories(); }
    public void addCategory(String name) { service.addCategory(name); }
    public void deleteCategory(String name) { service.deleteCategory(name); }
}