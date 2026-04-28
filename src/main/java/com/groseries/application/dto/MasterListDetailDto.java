package com.groseries.application.dto;

import java.math.BigDecimal;
import java.util.List;

public class MasterListDetailDto {
    private String month;
    private List<StoreItemsDto> stores;

    public MasterListDetailDto() {}

    public MasterListDetailDto(String month, List<StoreItemsDto> stores) {
        this.month = month;
        this.stores = stores;
    }

    public String month() { return month; }
    public List<StoreItemsDto> stores() { return stores; }

    public static class StoreItemsDto {
        private String storeName;
        private String storeColor;
        private String listName;
        private List<ItemDetailDto> items;
        private BigDecimal storeTotal;

        public StoreItemsDto() {}

        public StoreItemsDto(String storeName, String storeColor, String listName, List<ItemDetailDto> items, BigDecimal storeTotal) {
            this.storeName = storeName;
            this.storeColor = storeColor;
            this.listName = listName;
            this.items = items;
            this.storeTotal = storeTotal;
        }

        public String storeName() { return storeName; }
        public String storeColor() { return storeColor; }
        public String listName() { return listName; }
        public List<ItemDetailDto> items() { return items; }
        public BigDecimal storeTotal() { return storeTotal; }
    }

    public static class ItemDetailDto {
        private String productName;
        private int quantity;
        private String unit;
        private BigDecimal price;
        private BigDecimal total;

        public ItemDetailDto() {}

        public ItemDetailDto(String productName, int quantity, String unit, BigDecimal price, BigDecimal total) {
            this.productName = productName;
            this.quantity = quantity;
            this.unit = unit;
            this.price = price;
            this.total = total;
        }

        public String productName() { return productName; }
        public int quantity() { return quantity; }
        public String unit() { return unit; }
        public BigDecimal price() { return price; }
        public BigDecimal total() { return total; }
    }
}