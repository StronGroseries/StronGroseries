package com.groseries.presentation.controller;

import com.groseries.application.dto.StoreDto;
import com.groseries.application.service.StoreService;

import java.util.List;

public class StoreController {
    private final StoreService service;

    public StoreController(StoreService service) {
        this.service = service;
    }

    public List<StoreDto> getAllStores() { return service.getAllStores(); }
    public StoreDto getStoreById(Long id) { return service.getStoreById(id); }
    public StoreDto createStore(StoreDto dto) { return service.createStore(dto); }
    public StoreDto updateStore(Long id, StoreDto dto) { return service.updateStore(id, dto); }
    public void deleteStore(Long id) { service.deleteStore(id); }
}