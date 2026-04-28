package com.groseries.core.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ProductSuggestion {
    private String productId;
    private String productName;
    private String category;
    private double confidence;
    private String reason;
    private SuggestionType type;
    private Map<String, Object> metadata = new HashMap<>();

    public enum SuggestionType {
        FREQUENT_PURCHASE,
        RELATED_PRODUCT,
        REPLENISHMENT,
        SEASONAL,
        BUNDLE
    }

    public ProductSuggestion() {}

    public ProductSuggestion(String productId, String productName, String category,
                           double confidence, String reason, SuggestionType type,
                           Map<String, Object> metadata) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.confidence = confidence;
        this.reason = reason;
        this.type = type;
        this.metadata = metadata != null ? metadata : new HashMap<>();
    }

    public String productId() { return productId; }
    public String productName() { return productName; }
    public String category() { return category; }
    public double confidence() { return confidence; }
    public String reason() { return reason; }
    public SuggestionType type() { return type; }
    public Map<String, Object> metadata() { return metadata; }

    public void productId(String productId) { this.productId = productId; }
    public void productName(String productName) { this.productName = productName; }
    public void category(String category) { this.category = category; }
    public void confidence(double confidence) { this.confidence = confidence; }
    public void reason(String reason) { this.reason = reason; }
    public void type(SuggestionType type) { this.type = type; }
    public void metadata(Map<String, Object> metadata) { this.metadata = metadata; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String productId;
        private String productName;
        private String category;
        private double confidence;
        private String reason;
        private SuggestionType type;
        private Map<String, Object> metadata = new HashMap<>();

        public Builder productId(String productId) { this.productId = productId; return this; }
        public Builder productName(String productName) { this.productName = productName; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder confidence(double confidence) { this.confidence = confidence; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }
        public Builder type(SuggestionType type) { this.type = type; return this; }
        public Builder metadata(Map<String, Object> metadata) { this.metadata = metadata; return this; }

        public ProductSuggestion build() {
            return new ProductSuggestion(productId, productName, category, confidence, reason, type, metadata);
        }
    }
}