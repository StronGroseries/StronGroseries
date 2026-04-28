package com.groseries.domain.entity;

import java.math.BigDecimal;

public class GroceryItem extends BaseEntity {
    private Long groceryListId;
    private Long productId;
    private String productName;
    private int quantity;
    private String unit;
    private BigDecimal priceAtPurchase;
    private boolean checked;

    public GroceryItem() {}

    public GroceryItem(Long id, Long groceryListId, Long productId, String productName, int quantity, String unit, BigDecimal priceAtPurchase, boolean checked) {
        super(id);
        this.groceryListId = groceryListId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unit = unit;
        this.priceAtPurchase = priceAtPurchase;
        this.checked = checked;
    }

    public Long getGroceryListId() { return groceryListId; }
    public void setGroceryListId(Long groceryListId) { this.groceryListId = groceryListId; markUpdated(); }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; markUpdated(); }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; markUpdated(); }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; markUpdated(); }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; markUpdated(); }

    public BigDecimal getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(BigDecimal priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; markUpdated(); }

    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) { this.checked = checked; markUpdated(); }
}