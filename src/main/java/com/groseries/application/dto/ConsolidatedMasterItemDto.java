package com.groseries.application.dto;

public class ConsolidatedMasterItemDto {
    private String storeName;
    private String productName;
    private int quantity;
    private String unit;
    private java.math.BigDecimal price;
    private java.math.BigDecimal total;
    private String listName;

    public ConsolidatedMasterItemDto() {}

    public ConsolidatedMasterItemDto(String storeName, String productName, int quantity, String unit,
            java.math.BigDecimal price, java.math.BigDecimal total, String listName) {
        this.storeName = storeName;
        this.productName = productName;
        this.quantity = quantity;
        this.unit = unit;
        this.price = price;
        this.total = total;
        this.listName = listName;
    }

    public String storeName() { return storeName; }
    public String productName() { return productName; }
    public int quantity() { return quantity; }
    public String unit() { return unit; }
    public java.math.BigDecimal price() { return price; }
    public java.math.BigDecimal total() { return total; }
    public String listName() { return listName; }
}