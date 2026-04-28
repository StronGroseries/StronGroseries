package com.groseries.core.repository;

import com.groseries.core.model.UserContext;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface PurchaseHistoryRepository {
    List<PurchaseRecord> findByDateRange(UserContext context);
    List<PurchaseRecord> findFrequentPurchases(UserContext context, int minFrequency);
    Map<Long, Long> countPurchasesByProduct(UserContext context);
    List<PurchaseRecord> findByProductId(Long productId, UserContext context);

    class PurchaseRecord {
        private Long productId;
        private String productName;
        private String category;
        private Long storeId;
        private double price;
        private int quantity;
        private YearMonth purchaseMonth;

        public PurchaseRecord() {}

        public PurchaseRecord(Long productId, String productName, String category,
                            Long storeId, double price, int quantity, YearMonth purchaseMonth) {
            this.productId = productId;
            this.productName = productName;
            this.category = category;
            this.storeId = storeId;
            this.price = price;
            this.quantity = quantity;
            this.purchaseMonth = purchaseMonth;
        }

        public Long productId() { return productId; }
        public String productName() { return productName; }
        public String category() { return category; }
        public Long storeId() { return storeId; }
        public double price() { return price; }
        public int quantity() { return quantity; }
        public YearMonth purchaseMonth() { return purchaseMonth; }

        public void productId(Long productId) { this.productId = productId; }
        public void productName(String productName) { this.productName = productName; }
        public void category(String category) { this.category = category; }
        public void storeId(Long storeId) { this.storeId = storeId; }
        public void price(double price) { this.price = price; }
        public void quantity(int quantity) { this.quantity = quantity; }
        public void purchaseMonth(YearMonth purchaseMonth) { this.purchaseMonth = purchaseMonth; }
    }
}