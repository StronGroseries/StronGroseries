package com.groseries.presentation.controller;

import com.groseries.application.dto.GroceryItemDto;
import com.groseries.application.dto.GroceryListDto;
import com.groseries.application.service.GroceryListService;

import java.util.List;

public class GroceryListController {
    private final GroceryListService service;

    public GroceryListController(GroceryListService service) {
        this.service = service;
    }

    public List<GroceryListDto> getAllLists() { return service.getAllLists(); }
    public List<GroceryListDto> getListsByStore(Long storeId) { return service.getListsByStore(storeId); }
    public GroceryListDto getListById(Long id) { return service.getListById(id); }
    public GroceryListDto createList(GroceryListDto dto) { return service.createList(dto); }
    public GroceryListDto updateList(Long id, GroceryListDto dto) { return service.updateList(id, dto); }
    public void deleteList(Long id) { service.deleteList(id); }
    public void addItem(Long listId, Long productId, int quantity) { service.addItem(listId, productId, quantity); }
    public void toggleItemChecked(Long itemId) { service.toggleItemChecked(itemId); }
    public void deleteItem(Long itemId) { service.deleteItem(itemId); }
    public void undoAddItem(Long listId, Long productId) { service.undoAddItem(listId, productId); }
    public void undoRemoveItem(Long listId, Long productId, String productName, int quantity, String unit) {
        service.undoRemoveItem(listId, productId, productName, quantity, unit);
    }
    public void undoUpdateQuantity(Long itemId, int oldQuantity, String oldUnit) { service.undoUpdateQuantity(itemId, oldQuantity, oldUnit); }
    public void updateItemQuantity(Long itemId, int quantity, String unit) { service.updateItemQuantity(itemId, quantity, unit); }
    public List<GroceryItemDto> getItemsByListId(Long listId) { return service.getItemsByListId(listId); }
    public int getPurchaseFrequency(Long productId) { return service.getPurchaseFrequency(productId); }
    public int getPurchaseFrequencyByStore(Long productId, Long storeId) { return service.getPurchaseFrequencyByStore(productId, storeId); }
    public int getCompletedListStreak(Long storeId) { return service.getCompletedListStreak(storeId); }
    public int getTotalCompletedLists(Long storeId) { return service.getTotalCompletedLists(storeId); }
    public List<GroceryListDto> searchListsByItemName(String itemName) { return service.searchListsByItemName(itemName); }
    public List<GroceryListDto> searchListsByDateRange(java.time.YearMonth start, java.time.YearMonth end) {
        return service.searchListsByDateRange(start, end);
    }
}