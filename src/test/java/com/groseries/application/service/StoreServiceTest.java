package com.groseries.application.service;

import com.groseries.application.dto.StoreDto;
import com.groseries.domain.entity.Store;
import com.groseries.domain.exception.EntityNotFoundException;
import com.groseries.domain.repository.StoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreServiceTest {

    @Mock
    private StoreRepository storeRepository;

    private StoreService storeService;

    @BeforeEach
    void setUp() {
        storeService = new StoreService(storeRepository);
    }

    @Test
    void shouldReturnAllStores() {
        Store walmart = new Store(1L, "Walmart", "#FF0000");
        Store costco = new Store(2L, "Costco", "#00FF00");
        when(storeRepository.findAll()).thenReturn(Arrays.asList(walmart, costco));

        List<StoreDto> result = storeService.getAllStores();

        assertThat(result)
            .hasSize(2)
            .extracting(StoreDto::name)
            .containsExactly("Walmart", "Costco");
    }

    @Test
    void shouldReturnEmptyListWhenNoStores() {
        when(storeRepository.findAll()).thenReturn(Collections.emptyList());

        List<StoreDto> result = storeService.getAllStores();

        assertThat(result).isEmpty();
    }

    @Test
    void shouldGetStoreById() {
        Store store = new Store(1L, "Walmart", "#FF0000");
        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));

        StoreDto result = storeService.getStoreById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Walmart");
        assertThat(result.color()).isEqualTo("#FF0000");
    }

    @Test
    void shouldThrowExceptionWhenStoreNotFound() {
        when(storeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> storeService.getStoreById(999L))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Tienda");
    }

    @Test
    void shouldCreateStore() {
        StoreDto dto = new StoreDto(null, "Nuevo Super", "#0000FF");
        Store savedStore = new Store(1L, "Nuevo Super", "#0000FF");
        when(storeRepository.save(any(Store.class))).thenReturn(savedStore);

        StoreDto result = storeService.createStore(dto);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Nuevo Super");
        assertThat(result.color()).isEqualTo("#0000FF");
        verify(storeRepository, times(1)).save(any(Store.class));
    }

    @Test
    void shouldUpdateStoreNameAndColor() {
        Store existingStore = new Store(1L, "Viejo Nombre", "#FFFFFF");
        when(storeRepository.findById(1L)).thenReturn(Optional.of(existingStore));
        when(storeRepository.save(any(Store.class))).thenReturn(existingStore);

        StoreDto updateDto = new StoreDto(1L, "Nuevo Nombre", "#FF00FF");
        StoreDto result = storeService.updateStore(1L, updateDto);

        assertThat(result.name()).isEqualTo("Nuevo Nombre");
        assertThat(result.color()).isEqualTo("#FF00FF");
    }

    @Test
    void shouldDeleteStore() {
        Store store = new Store(1L, "Walmart", "#FF0000");
        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));
        doNothing().when(storeRepository).deleteById(1L);

        storeService.deleteStore(1L);

        verify(storeRepository, times(1)).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentStore() {
        when(storeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> storeService.deleteStore(999L))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Tienda");
    }
}