package com.groseries.domain.repository;

import com.groseries.domain.entity.GroceryList;

import java.util.List;
import java.util.Optional;

public interface GroceryListRepository {
    List<GroceryList> findAll();
    List<GroceryList> findByStoreId(Long storeId);
    Optional<GroceryList> findById(Long id);
    GroceryList save(GroceryList list);
    void deleteById(Long id);
    void deleteByMonth(java.time.YearMonth month);
    List<GroceryList> findCompletedByStoreId(Long storeId);
    int countCompletedByStoreId(Long storeId);
    List<GroceryList> findByDateRange(java.time.YearMonth start, java.time.YearMonth end);
    List<GroceryList> findByItemNameContains(String itemName);
}