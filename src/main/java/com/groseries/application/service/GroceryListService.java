package com.groseries.application.service;

import com.groseries.application.dto.GroceryItemDto;
import com.groseries.application.dto.GroceryListDto;
import com.groseries.application.validation.Validator;
import com.groseries.domain.entity.GroceryItem;
import com.groseries.domain.entity.GroceryList;
import com.groseries.domain.entity.Product;
import com.groseries.domain.entity.ProductPrice;
import com.groseries.domain.exception.EntityNotFoundException;
import com.groseries.domain.exception.ValidationException;
import com.groseries.domain.repository.GroceryItemRepository;
import com.groseries.domain.repository.GroceryListRepository;
import com.groseries.domain.repository.ProductPriceRepository;
import com.groseries.domain.repository.ProductRepository;
import com.groseries.domain.repository.StoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

public class GroceryListService {
    private static final Logger log = LoggerFactory.getLogger(GroceryListService.class);
    private final GroceryListRepository listRepository;
    private final GroceryItemRepository itemRepository;
    private final ProductRepository productRepository;
    private final ProductPriceRepository priceRepository;
    private final StoreRepository storeRepository;

    public GroceryListService(GroceryListRepository listRepository, GroceryItemRepository itemRepository,
                             ProductRepository productRepository, ProductPriceRepository priceRepository,
                             StoreRepository storeRepository) {
        this.listRepository = listRepository;
        this.itemRepository = itemRepository;
        this.productRepository = productRepository;
        this.priceRepository = priceRepository;
        this.storeRepository = storeRepository;
    }

    public List<GroceryListDto> getAllLists() {
        log.debug("Obteniendo todas las listas de compras");
        return listRepository.findAll().stream()
            .map(this::toDtoWithDetails)
            .collect(Collectors.toList());
    }

    public List<GroceryListDto> getListsByStore(Long storeId) {
        log.debug("Obteniendo listas para tienda: {}", storeId);
        return listRepository.findByStoreId(storeId).stream()
            .map(this::toDtoWithDetails)
            .collect(Collectors.toList());
    }

    public GroceryListDto getListById(Long id) {
        log.debug("Obteniendo lista por id: {}", id);
        GroceryList list = listRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Lista de compras", id));
        return toDtoWithDetails(list);
    }

    public GroceryListDto createList(GroceryListDto dto) {
        log.info("Creando nueva lista de compras: {}", dto.name());
        validateList(dto);
        GroceryList entity = new GroceryList();
        entity.setStoreId(dto.storeId());
        entity.setName(dto.name());
        entity.setMonth(dto.month());
        entity.setCompleted(false);
        GroceryList saved = listRepository.save(entity);
        log.info("Lista creada exitosamente con id: {}", saved.getId());
        return toDtoWithDetails(saved);
    }

    public GroceryListDto updateList(Long id, GroceryListDto dto) {
        log.info("Actualizando lista id: {}", id);
        validateList(dto);
        GroceryList existing = listRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Lista de compras", id));
        existing.setName(dto.name());
        existing.setMonth(dto.month());
        existing.setCompleted(dto.completed());
        GroceryList updated = listRepository.save(existing);
        log.info("Lista actualizada exitosamente: {}", id);
        return toDtoWithDetails(updated);
    }

    public void deleteList(Long id) {
        log.info("Eliminando lista id: {}", id);
        if (listRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Lista de compras", id);
        }
        itemRepository.deleteByGroceryListId(id);
        listRepository.deleteById(id);
        log.info("Lista eliminada: {}", id);
    }

    public void addItem(Long listId, Long productId, int quantity) {
        log.debug("Agregando producto {} a lista {} con cantidad {}", productId, listId, quantity);
        if (listRepository.findById(listId).isEmpty()) {
            throw new EntityNotFoundException("Lista de compras", listId);
        }
        if (productRepository.findById(productId).isEmpty()) {
            throw new EntityNotFoundException("Producto", productId);
        }

        List<GroceryItem> existingItems = itemRepository.findByGroceryListId(listId);
        boolean exists = existingItems.stream().anyMatch(i -> i.getProductId().equals(productId));
        if (exists) {
            log.warn("El producto {} ya existe en la lista {}", productId, listId);
            return;
        }

        BigDecimal currentPrice = priceRepository.findCurrentByProductId(productId)
            .map(ProductPrice::getPrice)
            .orElse(BigDecimal.ZERO);

        Product product = productRepository.findById(productId).orElse(null);

        GroceryItem item = new GroceryItem();
        item.setGroceryListId(listId);
        item.setProductId(productId);
        item.setProductName(product != null ? product.getName() : "");
        item.setQuantity(quantity);
        item.setUnit(product != null ? product.getUnit() : "");
        item.setPriceAtPurchase(currentPrice);
        item.setChecked(false);
        itemRepository.save(item);
        log.debug("Item agregado a lista");
    }

    public void toggleItemChecked(Long itemId) {
        log.debug("Toggling checked para item: {}", itemId);
        GroceryItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item", itemId));
        item.setChecked(!item.isChecked());
        itemRepository.save(item);
    }

    public void deleteItem(Long itemId) {
        log.debug("Eliminando item: {}", itemId);
        itemRepository.deleteById(itemId);
    }

    public void undoAddItem(Long listId, Long productId) {
        log.debug("Deshaciendo agregar item - listId: {}, productId: {}", listId, productId);
        List<GroceryItem> items = itemRepository.findByGroceryListId(listId);
        items.stream().filter(i -> i.getProductId().equals(productId))
            .findFirst()
            .ifPresent(i -> itemRepository.deleteById(i.getId()));
    }

    public void undoRemoveItem(Long listId, Long productId, String productName, int quantity, String unit) {
        log.debug("Deshaciendo remover item - listId: {}, productId: {}", listId, productId);
        BigDecimal currentPrice = priceRepository.findCurrentByProductId(productId)
            .map(ProductPrice::getPrice)
            .orElse(BigDecimal.ZERO);
        GroceryItem item = new GroceryItem();
        item.setGroceryListId(listId);
        item.setProductId(productId);
        item.setProductName(productName);
        item.setQuantity(quantity);
        item.setUnit(unit);
        item.setPriceAtPurchase(currentPrice);
        item.setChecked(false);
        itemRepository.save(item);
    }

    public void undoUpdateQuantity(Long itemId, int oldQuantity, String oldUnit) {
        log.debug("Deshaciendo actualizar cantidad - itemId: {}", itemId);
        GroceryItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item", itemId));
        item.setQuantity(oldQuantity);
        item.setUnit(oldUnit);
        itemRepository.save(item);
    }

    public void updateItemQuantity(Long itemId, int quantity, String unit) {
        log.debug("Actualizando cantidad de item: {} a {} {}", itemId, quantity, unit);
        GroceryItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item", itemId));
        item.setQuantity(quantity);
        item.setUnit(unit);
        itemRepository.save(item);
    }

    public List<GroceryItemDto> getItemsByListId(Long listId) {
        log.debug("Obteniendo items para lista: {}", listId);
        return itemRepository.findByGroceryListId(listId).stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public int getPurchaseFrequency(Long productId) {
        return itemRepository.countByProductId(productId);
    }

    public int getPurchaseFrequencyByStore(Long productId, Long storeId) {
        List<Long> storeIds = itemRepository.findStoreIdsByProductId(productId);
        if (storeIds.contains(storeId)) {
            return itemRepository.countByProductId(productId);
        }
        return 0;
    }

    public int getCompletedListStreak(Long storeId) {
        List<GroceryList> completedLists = listRepository.findCompletedByStoreId(storeId);
        if (completedLists.isEmpty()) return 0;

        int streak = 0;
        YearMonth current = YearMonth.now();
        for (GroceryList list : completedLists) {
            if (list.getMonth().equals(current) || list.getMonth().equals(current.minusMonths(1))) {
                streak++;
                current = current.minusMonths(1);
            } else {
                break;
            }
        }
        return streak;
    }

    public int getTotalCompletedLists(Long storeId) {
        return listRepository.countCompletedByStoreId(storeId);
    }

    public List<GroceryListDto> searchListsByItemName(String itemName) {
        log.debug("Buscando listas por nombre de item: {}", itemName);
        return listRepository.findByItemNameContains(itemName).stream()
            .map(this::toDtoWithDetails)
            .collect(Collectors.toList());
    }

    public List<GroceryListDto> searchListsByDateRange(YearMonth start, YearMonth end) {
        log.debug("Buscando listas por rango de fechas: {} - {}", start, end);
        return listRepository.findByDateRange(start, end).stream()
            .map(this::toDtoWithDetails)
            .collect(Collectors.toList());
    }

    private void validateList(GroceryListDto dto) {
        Validator.of(dto)
            .isNotEmpty(dto.name(), "nombre")
            .isNotNull(dto.storeId(), "tienda")
            .check(dto.month() != null, "mes no puede ser nulo")
            .validate();
    }

    private GroceryListDto toDtoWithDetails(GroceryList list) {
        String storeName = storeRepository.findById(list.getStoreId())
            .map(s -> s.getName())
            .orElse("");
        List<GroceryItem> items = itemRepository.findByGroceryListId(list.getId());
        int itemCount = items.size();
        BigDecimal total = items.stream()
            .map(i -> {
                BigDecimal price = i.getPriceAtPurchase() != null ? i.getPriceAtPurchase() : BigDecimal.ZERO;
                return price.multiply(BigDecimal.valueOf(i.getQuantity()));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new GroceryListDto(
            list.getId(), list.getStoreId(), storeName, list.getName(),
            list.getMonth(), list.isCompleted(), itemCount, total
        );
    }

    private GroceryItemDto toItemDto(GroceryItem item) {
        String productName = item.getProductName() != null && !item.getProductName().isEmpty()
            ? item.getProductName()
            : (productRepository.findById(item.getProductId()).map(Product::getName).orElse(""));
        String unit = item.getUnit() != null && !item.getUnit().isEmpty()
            ? item.getUnit()
            : (productRepository.findById(item.getProductId()).map(Product::getUnit).orElse(""));
        BigDecimal currentPrice = priceRepository.findCurrentByProductId(item.getProductId())
            .map(ProductPrice::getPrice)
            .orElse(null);

        return new GroceryItemDto(
            item.getId(), item.getGroceryListId(), item.getProductId(),
            productName, unit, item.getQuantity(),
            item.getPriceAtPurchase(), currentPrice, item.isChecked()
        );
    }
}