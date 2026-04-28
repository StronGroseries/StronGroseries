package com.groseries.core.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public final class Insight {
    private String id;
    private InsightType type;
    private String title;
    private String description;
    private double severity;
    private String entityId;
    private String entityName;
    private Map<String, Object> details = new HashMap<>();
    private LocalDateTime detectedAt = LocalDateTime.now();

    public enum InsightType {
        ANOMALY_PRICE,
        ANOMALY_PURCHASE,
        ANOMALY_SPENDING,
        HABIT_CHANGE,
        DUPLICATE_PURCHASE,
        SEASONAL_PATTERN,
        TREND_ALERT
    }

    public Insight() {}

    public Insight(String id, InsightType type, String title, String description,
                  double severity, String entityId, String entityName,
                  Map<String, Object> details, LocalDateTime detectedAt) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.entityId = entityId;
        this.entityName = entityName;
        this.details = details != null ? details : new HashMap<>();
        this.detectedAt = detectedAt;
    }

    public String id() { return id; }
    public InsightType type() { return type; }
    public String title() { return title; }
    public String description() { return description; }
    public double severity() { return severity; }
    public String entityId() { return entityId; }
    public String entityName() { return entityName; }
    public Map<String, Object> details() { return details; }
    public LocalDateTime detectedAt() { return detectedAt; }

    public void id(String id) { this.id = id; }
    public void type(InsightType type) { this.type = type; }
    public void title(String title) { this.title = title; }
    public void description(String description) { this.description = description; }
    public void severity(double severity) { this.severity = severity; }
    public void entityId(String entityId) { this.entityId = entityId; }
    public void entityName(String entityName) { this.entityName = entityName; }
    public void details(Map<String, Object> details) { this.details = details; }
    public void detectedAt(LocalDateTime detectedAt) { this.detectedAt = detectedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String id;
        private InsightType type;
        private String title;
        private String description;
        private double severity;
        private String entityId;
        private String entityName;
        private Map<String, Object> details = new HashMap<>();
        private LocalDateTime detectedAt = LocalDateTime.now();

        public Builder id(String id) { this.id = id; return this; }
        public Builder type(InsightType type) { this.type = type; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder severity(double severity) { this.severity = severity; return this; }
        public Builder entityId(String entityId) { this.entityId = entityId; return this; }
        public Builder entityName(String entityName) { this.entityName = entityName; return this; }
        public Builder details(Map<String, Object> details) { this.details = details; return this; }
        public Builder detectedAt(LocalDateTime detectedAt) { this.detectedAt = detectedAt; return this; }

        public Insight build() {
            return new Insight(id, type, title, description, severity, entityId, entityName, details, detectedAt);
        }
    }
}