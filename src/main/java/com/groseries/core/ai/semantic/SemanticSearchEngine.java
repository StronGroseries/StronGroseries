package com.groseries.core.ai.semantic;

import com.groseries.core.model.SearchResult;
import java.util.List;

public interface SemanticSearchEngine {
    List<SearchResult> search(String query, int maxResults);
    void indexProducts();
    boolean isAvailable();
}