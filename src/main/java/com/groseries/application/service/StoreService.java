package com.groseries.application.service;

import com.groseries.application.dto.StoreDto;
import com.groseries.application.mapper.StoreMapper;
import com.groseries.application.validation.Validator;
import com.groseries.domain.entity.Store;
import com.groseries.domain.exception.EntityNotFoundException;
import com.groseries.domain.repository.StoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class StoreService {
    private static final Logger log = LoggerFactory.getLogger(StoreService.class);
    private final StoreRepository storeRepository;

    public StoreService(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    public List<StoreDto> getAllStores() {
        log.debug("Obteniendo todas las tiendas");
        return storeRepository.findAll().stream()
            .map(StoreMapper::toDto)
            .collect(java.util.stream.Collectors.toList());
    }

    public StoreDto getStoreById(Long id) {
        log.debug("Obteniendo tienda por id: {}", id);
        Store store = storeRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Tienda", id));
        return StoreMapper.toDto(store);
    }

    public StoreDto createStore(StoreDto dto) {
        log.info("Creando nueva tienda: {}", dto.name());
        validateStore(dto);
        Store saved = storeRepository.save(StoreMapper.toEntity(dto));
        log.info("Tienda creada exitosamente con id: {}", saved.getId());
        return StoreMapper.toDto(saved);
    }

    public StoreDto updateStore(Long id, StoreDto dto) {
        log.info("Actualizando tienda id: {}", id);
        validateStore(dto);
        Store existing = storeRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Tienda", id));
        existing.setName(dto.name());
        existing.setColor(dto.color());
        Store updated = storeRepository.save(existing);
        log.info("Tienda actualizada exitosamente: {}", id);
        return StoreMapper.toDto(updated);
    }

    public void deleteStore(Long id) {
        log.info("Eliminando tienda id: {}", id);
        if (storeRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Tienda", id);
        }
        storeRepository.deleteById(id);
        log.info("Tienda eliminada: {}", id);
    }

    private void validateStore(StoreDto dto) {
        Validator.of(dto)
            .isNotEmpty(dto.name(), "nombre")
            .hasMaxLength(dto.name(), "nombre", 100)
            .validate();
    }
}