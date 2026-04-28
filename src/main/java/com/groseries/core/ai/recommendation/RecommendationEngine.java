package com.groseries.core.ai.recommendation;

import com.groseries.core.model.ProductSuggestion;
import com.groseries.core.model.UserContext;

import java.util.List;

public interface RecommendationEngine {
    List<ProductSuggestion> recommend(UserContext context);
    List<ProductSuggestion> recommendRelated(Long productId, UserContext context);
    List<ProductSuggestion> recommendReplenishment(UserContext context);
    boolean isAvailable();
}