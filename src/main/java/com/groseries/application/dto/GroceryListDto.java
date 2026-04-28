package com.groseries.application.dto;

import java.time.YearMonth;

public class GroceryListDto {
    private Long id;
    private Long storeId;
    private String storeName;
    private String name;
    private YearMonth month;
    private boolean completed;
    private int itemCount;
    private java.math.BigDecimal estimatedTotal;

    public GroceryListDto() {}

    public GroceryListDto(Long id, Long storeId, String storeName, String name, YearMonth month,
                          boolean completed, int itemCount, java.math.BigDecimal estimatedTotal) {
        this.id = id;
        this.storeId = storeId;
        this.storeName = storeName;
        this.name = name;
        this.month = month;
        this.completed = completed;
        this.itemCount = itemCount;
        this.estimatedTotal = estimatedTotal;
    }

    public Long id() { return id; }
    public Long storeId() { return storeId; }
    public String storeName() { return storeName; }
    public String name() { return name; }
    public YearMonth month() { return month; }
    public boolean completed() { return completed; }
    public int itemCount() { return itemCount; }
    public java.math.BigDecimal estimatedTotal() { return estimatedTotal; }
}