package com.groseries.core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class UserContext {
    private String userId = "default";
    private LocalDate analysisStartDate = LocalDate.now().minusMonths(3);
    private LocalDate analysisEndDate = LocalDate.now();
    private Double monthlyBudget;
    private List<String> preferredStoreIds = new ArrayList<>();
    private List<String> excludedCategories = new ArrayList<>();

    public UserContext() {}

    public UserContext(String userId, LocalDate analysisStartDate, LocalDate analysisEndDate,
                      Double monthlyBudget, List<String> preferredStoreIds,
                      List<String> excludedCategories) {
        this.userId = userId;
        this.analysisStartDate = analysisStartDate;
        this.analysisEndDate = analysisEndDate;
        this.monthlyBudget = monthlyBudget;
        this.preferredStoreIds = preferredStoreIds != null ? preferredStoreIds : new ArrayList<>();
        this.excludedCategories = excludedCategories != null ? excludedCategories : new ArrayList<>();
    }

    public String userId() { return userId; }
    public LocalDate analysisStartDate() { return analysisStartDate; }
    public LocalDate analysisEndDate() { return analysisEndDate; }
    public Double monthlyBudget() { return monthlyBudget; }
    public List<String> preferredStoreIds() { return preferredStoreIds; }
    public List<String> excludedCategories() { return excludedCategories; }

    public void userId(String userId) { this.userId = userId; }
    public void analysisStartDate(LocalDate analysisStartDate) { this.analysisStartDate = analysisStartDate; }
    public void analysisEndDate(LocalDate analysisEndDate) { this.analysisEndDate = analysisEndDate; }
    public void monthlyBudget(Double monthlyBudget) { this.monthlyBudget = monthlyBudget; }
    public void preferredStoreIds(List<String> preferredStoreIds) { this.preferredStoreIds = preferredStoreIds; }
    public void excludedCategories(List<String> excludedCategories) { this.excludedCategories = excludedCategories; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String userId = "default";
        private LocalDate analysisStartDate = LocalDate.now().minusMonths(3);
        private LocalDate analysisEndDate = LocalDate.now();
        private Double monthlyBudget;
        private List<String> preferredStoreIds = new ArrayList<>();
        private List<String> excludedCategories = new ArrayList<>();

        public Builder userId(String userId) { this.userId = userId; return this; }
        public Builder analysisStartDate(LocalDate analysisStartDate) { this.analysisStartDate = analysisStartDate; return this; }
        public Builder analysisEndDate(LocalDate analysisEndDate) { this.analysisEndDate = analysisEndDate; return this; }
        public Builder monthlyBudget(Double monthlyBudget) { this.monthlyBudget = monthlyBudget; return this; }
        public Builder preferredStoreIds(List<String> preferredStoreIds) { this.preferredStoreIds = preferredStoreIds; return this; }
        public Builder excludedCategories(List<String> excludedCategories) { this.excludedCategories = excludedCategories; return this; }

        public UserContext build() {
            return new UserContext(userId, analysisStartDate, analysisEndDate, monthlyBudget, preferredStoreIds, excludedCategories);
        }
    }
}