package com.groseries.application.dto;

public class ProductDto {
    private Long id;
    private Long storeId;
    private String storeName;
    private String name;
    private String barcode;
    private String unit;
    private String productType;
    private String category;
    private java.math.BigDecimal currentPrice;

    public ProductDto() {}

    public ProductDto(Long id, Long storeId, String storeName, String name, String barcode,
                      String unit, String productType, String category, java.math.BigDecimal currentPrice) {
        this.id = id;
        this.storeId = storeId;
        this.storeName = storeName;
        this.name = name;
        this.barcode = barcode;
        this.unit = unit;
        this.productType = productType;
        this.category = category;
        this.currentPrice = currentPrice;
    }

    public Long id() { return id; }
    public Long storeId() { return storeId; }
    public String storeName() { return storeName; }
    public String name() { return name; }
    public String barcode() { return barcode; }
    public String unit() { return unit; }
    public String productType() { return productType; }
    public String category() { return category; }
    public java.math.BigDecimal currentPrice() { return currentPrice; }
}