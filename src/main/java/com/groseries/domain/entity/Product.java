package com.groseries.domain.entity;

public class Product extends BaseEntity {
    private Long storeId;
    private String name;
    private String barcode;
    private String unit;
    private String productType;
    private String category;

    public Product() {}

    public Product(Long id, Long storeId, String name, String barcode, String unit, String productType, String category) {
        super(id);
        this.storeId = storeId;
        this.name = name;
        this.barcode = barcode;
        this.unit = unit;
        this.productType = productType;
        this.category = category;
    }

    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; markUpdated(); }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; markUpdated(); }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; markUpdated(); }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; markUpdated(); }

    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; markUpdated(); }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; markUpdated(); }
}