package com.groseries.core.service;

import com.groseries.core.model.*;

import java.util.List;

public interface AIService {
    List<ProductSuggestion> recommend(UserContext context);
    BudgetForecast forecast(UserContext context);
    List<SearchResult> semanticSearch(String query);
    List<SearchResult> semanticSearch(String query, int maxResults);
    List<Insight> detectAnomalies();
    List<Insight> detectAnomalies(UserContext context);
    boolean isAvailable();
    void initialize();
    void shutdown();
}