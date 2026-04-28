package com.groseries.core.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public final class BudgetForecast {
    private double predictedTotal;
    private double lowerBound;
    private double upperBound;
    private double variancePercent;
    private double trendPercent;
    private BudgetAlert alert = BudgetAlert.NONE;
    private Map<String, CategoryForecast> categoryBreakdown = new HashMap<>();
    private LocalDateTime generatedAt = LocalDateTime.now();

    public enum BudgetAlert {
        NONE,
        WARNING,
        CRITICAL,
        ON_TRACK
    }

    public static class CategoryForecast {
        private String category;
        private double predicted;
        private double lowerBound;
        private double upperBound;

        public CategoryForecast() {}

        public CategoryForecast(String category, double predicted, double lowerBound, double upperBound) {
            this.category = category;
            this.predicted = predicted;
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
        }

        public String category() { return category; }
        public double predicted() { return predicted; }
        public double lowerBound() { return lowerBound; }
        public double upperBound() { return upperBound; }

        public void category(String category) { this.category = category; }
        public void predicted(double predicted) { this.predicted = predicted; }
        public void lowerBound(double lowerBound) { this.lowerBound = lowerBound; }
        public void upperBound(double upperBound) { this.upperBound = upperBound; }
    }

    public BudgetForecast() {}

    public BudgetForecast(double predictedTotal, double lowerBound, double upperBound,
                         double variancePercent, double trendPercent, BudgetAlert alert,
                         Map<String, CategoryForecast> categoryBreakdown,
                         LocalDateTime generatedAt) {
        this.predictedTotal = predictedTotal;
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.variancePercent = variancePercent;
        this.trendPercent = trendPercent;
        this.alert = alert;
        this.categoryBreakdown = categoryBreakdown != null ? categoryBreakdown : new HashMap<>();
        this.generatedAt = generatedAt;
    }

    public double predictedTotal() { return predictedTotal; }
    public double lowerBound() { return lowerBound; }
    public double upperBound() { return upperBound; }
    public double variancePercent() { return variancePercent; }
    public double trendPercent() { return trendPercent; }
    public BudgetAlert alert() { return alert; }
    public Map<String, CategoryForecast> categoryBreakdown() { return categoryBreakdown; }
    public LocalDateTime generatedAt() { return generatedAt; }

    public void predictedTotal(double predictedTotal) { this.predictedTotal = predictedTotal; }
    public void lowerBound(double lowerBound) { this.lowerBound = lowerBound; }
    public void upperBound(double upperBound) { this.upperBound = upperBound; }
    public void variancePercent(double variancePercent) { this.variancePercent = variancePercent; }
    public void trendPercent(double trendPercent) { this.trendPercent = trendPercent; }
    public void alert(BudgetAlert alert) { this.alert = alert; }
    public void categoryBreakdown(Map<String, CategoryForecast> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }
    public void generatedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private double predictedTotal;
        private double lowerBound;
        private double upperBound;
        private double variancePercent;
        private double trendPercent;
        private BudgetAlert alert = BudgetAlert.NONE;
        private Map<String, CategoryForecast> categoryBreakdown = new HashMap<>();
        private LocalDateTime generatedAt = LocalDateTime.now();

        public Builder predictedTotal(double predictedTotal) { this.predictedTotal = predictedTotal; return this; }
        public Builder lowerBound(double lowerBound) { this.lowerBound = lowerBound; return this; }
        public Builder upperBound(double upperBound) { this.upperBound = upperBound; return this; }
        public Builder variancePercent(double variancePercent) { this.variancePercent = variancePercent; return this; }
        public Builder trendPercent(double trendPercent) { this.trendPercent = trendPercent; return this; }
        public Builder alert(BudgetAlert alert) { this.alert = alert; return this; }
        public Builder categoryBreakdown(Map<String, CategoryForecast> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; return this; }
        public Builder generatedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; return this; }

        public BudgetForecast build() {
            return new BudgetForecast(predictedTotal, lowerBound, upperBound, variancePercent, trendPercent, alert, categoryBreakdown, generatedAt);
        }
    }
}