package com.groseries.application.dto;

import java.math.BigDecimal;

public class MasterListItemDto {
    private String month;
    private String storeName;
    private String listName;
    private int itemCount;
    private BigDecimal estimatedTotal;

    public MasterListItemDto() {}

    public MasterListItemDto(String month, String storeName, String listName, int itemCount, BigDecimal estimatedTotal) {
        this.month = month;
        this.storeName = storeName;
        this.listName = listName;
        this.itemCount = itemCount;
        this.estimatedTotal = estimatedTotal;
    }

    public String month() { return month; }
    public String storeName() { return storeName; }
    public String listName() { return listName; }
    public int itemCount() { return itemCount; }
    public BigDecimal estimatedTotal() { return estimatedTotal; }
}