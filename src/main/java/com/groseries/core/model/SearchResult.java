package com.groseries.core.model;

public final class SearchResult {
    private String productId;
    private String productName;
    private String category;
    private double relevanceScore;
    private String matchedOn;
    private double price;
    private String storeId;

    public SearchResult() {}

    public SearchResult(String productId, String productName, String category,
                       double relevanceScore, String matchedOn, double price,
                       String storeId) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.relevanceScore = relevanceScore;
        this.matchedOn = matchedOn;
        this.price = price;
        this.storeId = storeId;
    }

    public String productId() { return productId; }
    public String productName() { return productName; }
    public String category() { return category; }
    public double relevanceScore() { return relevanceScore; }
    public String matchedOn() { return matchedOn; }
    public double price() { return price; }
    public String storeId() { return storeId; }

    public void productId(String productId) { this.productId = productId; }
    public void productName(String productName) { this.productName = productName; }
    public void category(String category) { this.category = category; }
    public void relevanceScore(double relevanceScore) { this.relevanceScore = relevanceScore; }
    public void matchedOn(String matchedOn) { this.matchedOn = matchedOn; }
    public void price(double price) { this.price = price; }
    public void storeId(String storeId) { this.storeId = storeId; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String productId;
        private String productName;
        private String category;
        private double relevanceScore;
        private String matchedOn;
        private double price;
        private String storeId;

        public Builder productId(String productId) { this.productId = productId; return this; }
        public Builder productName(String productName) { this.productName = productName; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder relevanceScore(double relevanceScore) { this.relevanceScore = relevanceScore; return this; }
        public Builder matchedOn(String matchedOn) { this.matchedOn = matchedOn; return this; }
        public Builder price(double price) { this.price = price; return this; }
        public Builder storeId(String storeId) { this.storeId = storeId; return this; }

        public SearchResult build() {
            return new SearchResult(productId, productName, category, relevanceScore, matchedOn, price, storeId);
        }
    }
}