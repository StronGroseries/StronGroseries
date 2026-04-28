package com.groseries.application.dto;

import java.math.BigDecimal;

public class GroceryItemDto {
    private Long id;
    private Long groceryListId;
    private Long productId;
    private String productName;
    private String unit;
    private int quantity;
    private BigDecimal priceAtPurchase;
    private BigDecimal currentPrice;
    private boolean checked;

    public GroceryItemDto() {}

    public GroceryItemDto(Long id, Long groceryListId, Long productId, String productName,
                           String unit, int quantity, BigDecimal priceAtPurchase,
                           BigDecimal currentPrice, boolean checked) {
        this.id = id;
        this.groceryListId = groceryListId;
        this.productId = productId;
        this.productName = productName;
        this.unit = unit;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
        this.currentPrice = currentPrice;
        this.checked = checked;
    }

    public Long id() { return id; }
    public Long groceryListId() { return groceryListId; }
    public Long productId() { return productId; }
    public String productName() { return productName; }
    public String unit() { return unit; }
    public int quantity() { return quantity; }
    public BigDecimal priceAtPurchase() { return priceAtPurchase; }
    public BigDecimal currentPrice() { return currentPrice; }
    public boolean checked() { return checked; }
}