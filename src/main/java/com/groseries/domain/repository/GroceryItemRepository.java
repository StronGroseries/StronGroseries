package com.groseries.domain.repository;

import com.groseries.domain.entity.GroceryItem;

import java.util.List;
import java.util.Optional;

public interface GroceryItemRepository {
    List<GroceryItem> findByGroceryListId(Long groceryListId);
    Optional<GroceryItem> findById(Long id);
    GroceryItem save(GroceryItem item);
    void deleteById(Long id);
    void deleteByGroceryListId(Long groceryListId);
    int countByProductId(Long productId);
    List<Long> findStoreIdsByProductId(Long productId);
}