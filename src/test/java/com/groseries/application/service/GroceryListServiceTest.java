package com.groseries.application.service;

import com.groseries.application.dto.GroceryItemDto;
import com.groseries.application.dto.GroceryListDto;
import com.groseries.domain.entity.*;
import com.groseries.domain.exception.EntityNotFoundException;
import com.groseries.domain.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroceryListServiceTest {

    @Mock
    private GroceryListRepository listRepository;

    @Mock
    private GroceryItemRepository itemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductPriceRepository priceRepository;

    @Mock
    private StoreRepository storeRepository;

    private GroceryListService service;

    @BeforeEach
    void setUp() {
        service = new GroceryListService(listRepository, itemRepository, productRepository, priceRepository, storeRepository);
    }

    @Test
    void shouldReturnAllLists() {
        GroceryList list1 = new GroceryList(1L, 100L, "Lista 1", YearMonth.of(2026, 4), false);
        GroceryList list2 = new GroceryList(2L, 100L, "Lista 2", YearMonth.of(2026, 4), true);
        when(listRepository.findAll()).thenReturn(Arrays.asList(list1, list2));
        when(storeRepository.findById(100L)).thenReturn(Optional.of(new Store(100L, "Walmart", null)));
        when(itemRepository.findByGroceryListId(1L)).thenReturn(Collections.emptyList());
        when(itemRepository.findByGroceryListId(2L)).thenReturn(Collections.emptyList());

        List<GroceryListDto> result = service.getAllLists();

        assertThat(result)
            .as("Should return 2 lists")
            .hasSize(2)
            .extracting(GroceryListDto::name)
            .containsExactly("Lista 1", "Lista 2");
    }

    @Test
    void shouldGetListById() {
        GroceryList list = new GroceryList(1L, 100L, "Mi Lista", YearMonth.of(2026, 4), false);
        when(listRepository.findById(1L)).thenReturn(Optional.of(list));
        when(storeRepository.findById(100L)).thenReturn(Optional.of(new Store(100L, "Walmart", null)));
        when(itemRepository.findByGroceryListId(1L)).thenReturn(Collections.emptyList());

        GroceryListDto result = service.getListById(1L);

        assertThat(result)
            .returns(1L, GroceryListDto::id)
            .returns("Mi Lista", GroceryListDto::name)
            .returns(YearMonth.of(2026, 4), GroceryListDto::month);
    }

    @Test
    void shouldThrowExceptionWhenListNotFound() {
        when(listRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getListById(999L))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Lista de compras");
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentList() {
        when(listRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteList(999L))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Lista de compras");
    }

    @Test
    void shouldCreateListWithCorrectMonth() {
        GroceryListDto dto = new GroceryListDto(null, 100L, "Walmart", "Abril 2026",
            YearMonth.of(2026, 4), false, 0, BigDecimal.ZERO);
        when(storeRepository.findById(100L)).thenReturn(Optional.of(new Store(100L, "Walmart", null)));

        GroceryList savedList = new GroceryList(1L, 100L, "Abril 2026", YearMonth.of(2026, 4), false);
        when(listRepository.save(any(GroceryList.class))).thenReturn(savedList);
        when(itemRepository.findByGroceryListId(1L)).thenReturn(Collections.emptyList());

        GroceryListDto result = service.createList(dto);

        assertThat(result)
            .as("Created list should have ID 1")
            .returns(1L, GroceryListDto::id)
            .returns(YearMonth.of(2026, 4), GroceryListDto::month);
    }

    @Test
    void shouldMarkListAsCompleted() {
        GroceryList list = new GroceryList(1L, 100L, "Lista", YearMonth.of(2026, 4), false);
        when(listRepository.findById(1L)).thenReturn(Optional.of(list));
        when(listRepository.save(any(GroceryList.class))).thenReturn(list);
        when(storeRepository.findById(100L)).thenReturn(Optional.of(new Store(100L, "Walmart", null)));
        when(itemRepository.findByGroceryListId(1L)).thenReturn(Collections.emptyList());

        GroceryListDto updateDto = new GroceryListDto(1L, 100L, "Walmart", "Lista",
            YearMonth.of(2026, 4), true, 0, BigDecimal.ZERO);
        GroceryListDto result = service.updateList(1L, updateDto);

        assertThat(result.completed())
            .as("List should be marked as completed")
            .isTrue();
    }

    @Test
    void shouldDeleteListAndItsItems() {
        GroceryList list = new GroceryList(1L, 100L, "Lista", YearMonth.of(2026, 4), false);
        when(listRepository.findById(1L)).thenReturn(Optional.of(list));
        doNothing().when(itemRepository).deleteByGroceryListId(1L);
        doNothing().when(listRepository).deleteById(1L);

        service.deleteList(1L);

        verify(itemRepository, times(1)).deleteByGroceryListId(1L);
        verify(listRepository, times(1)).deleteById(1L);
    }

    @Test
    void shouldCalculateEstimatedTotal() {
        GroceryList list = new GroceryList(1L, 100L, "Lista con Items", YearMonth.of(2026, 4), false);
        when(listRepository.findById(1L)).thenReturn(Optional.of(list));
        when(storeRepository.findById(100L)).thenReturn(Optional.of(new Store(100L, "Walmart", null)));

        GroceryItem item1 = new GroceryItem(1L, 1L, 10L, "Leche", 2, "Litro", BigDecimal.valueOf(25.50), false);
        GroceryItem item2 = new GroceryItem(2L, 1L, 20L, "Pan", 1, "Pieza", BigDecimal.valueOf(100.00), false);
        when(itemRepository.findByGroceryListId(1L)).thenReturn(Arrays.asList(item1, item2));

        GroceryListDto result = service.getListById(1L);

        BigDecimal expectedTotal = BigDecimal.valueOf(25.50 * 2 + 100.00 * 1);
        assertThat(result.estimatedTotal())
            .as("Total should be 151.00")
            .isEqualByComparingTo(expectedTotal);
    }

    @Test
    void shouldGetItemsByListId() {
        GroceryItem item1 = new GroceryItem(1L, 1L, 10L, "Leche", 2, "Litro", BigDecimal.valueOf(25.00), false);
        GroceryItem item2 = new GroceryItem(2L, 1L, 20L, "Pan", 1, "Pieza", BigDecimal.valueOf(50.00), true);

        Product product1 = new Product(10L, 100L, "Leche", null, "Litro", "Recurrente", "Lacteos");
        Product product2 = new Product(20L, 100L, "Pan", null, "Pieza", "Recurrente", "Panaderia");

        when(itemRepository.findByGroceryListId(1L)).thenReturn(Arrays.asList(item1, item2));

        List<GroceryItemDto> result = service.getItemsByListId(1L);

        assertThat(result)
            .as("Should return 2 items")
            .hasSize(2)
            .extracting(GroceryItemDto::productName)
            .containsExactly("Leche", "Pan");
    }

    @Test
    void shouldAddItemWithCurrentPrice() {
        GroceryList list = new GroceryList(1L, 100L, "Lista", YearMonth.of(2026, 4), false);
        when(listRepository.findById(1L)).thenReturn(Optional.of(list));
        Product product = new Product(10L, 100L, "Leche", null, "Litro", "Recurrente", "Lacteos");
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(priceRepository.findCurrentByProductId(10L))
            .thenReturn(Optional.of(new ProductPrice(1L, 10L, BigDecimal.valueOf(25.50), LocalDate.now())));
        when(itemRepository.save(any(GroceryItem.class))).thenAnswer(i -> {
            GroceryItem item = i.getArgument(0);
            item.setId(1L);
            return item;
        });

        service.addItem(1L, 10L, 3);

        verify(itemRepository).save(argThat(item ->
            item.getQuantity() == 3 &&
            item.getPriceAtPurchase().compareTo(BigDecimal.valueOf(25.50)) == 0
        ));
    }

    @Test
    void shouldThrowExceptionWhenAddingItemToNonExistentList() {
        when(listRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addItem(999L, 10L, 1))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Lista de compras");
    }
}