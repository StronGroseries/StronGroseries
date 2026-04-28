package com.groseries.infrastructure.ai;

import com.groseries.core.ai.anomaly.InsightEngine;
import com.groseries.core.ai.prediction.ForecastEngine;
import com.groseries.core.ai.recommendation.RecommendationEngine;
import com.groseries.core.ai.semantic.SemanticSearchEngine;
import com.groseries.core.model.*;
import com.groseries.core.service.AIService;
import com.groseries.infrastructure.ai.anomaly.LocalInsightEngine;
import com.groseries.infrastructure.ai.prediction.LocalForecastEngine;
import com.groseries.infrastructure.ai.recommendation.LocalRecommendationEngine;
import com.groseries.infrastructure.ai.semantic.LocalSemanticSearchEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.*;

public class LocalAIService implements AIService {
    private static final Logger logger = LoggerFactory.getLogger(LocalAIService.class);
    private static LocalAIService instance;

    private final RecommendationEngine recommendationEngine;
    private final ForecastEngine forecastEngine;
    private final SemanticSearchEngine semanticSearchEngine;
    private final InsightEngine insightEngine;

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private volatile boolean initialized = false;
    private volatile boolean available = false;

    private LocalAIService() {
        this.recommendationEngine = new LocalRecommendationEngine();
        this.forecastEngine = new LocalForecastEngine();
        this.semanticSearchEngine = new LocalSemanticSearchEngine();
        this.insightEngine = new LocalInsightEngine();
    }

    public static synchronized LocalAIService getInstance() {
        if (instance == null) {
            instance = new LocalAIService();
        }
        return instance;
    }

    @Override
    public void initialize() {
        if (initialized) {
            return;
        }

        long startTime = System.currentTimeMillis();
        logger.info("Inicializando motor de IA local...");

        try {
            semanticSearchEngine.indexProducts();
            available = true;
            initialized = true;
            long initTime = System.currentTimeMillis() - startTime;
            logger.info("Motor de IA local inicializado en {} ms", initTime);
        } catch (Exception e) {
            logger.error("Error al inicializar motor de IA local", e);
            available = false;
        }
    }

    @Override
    public void shutdown() {
        initialized = false;
        available = false;
        executor.shutdown();
        logger.info("Motor de IA local apagado");
    }

    @Override
    public List<ProductSuggestion> recommend(UserContext context) {
        if (!isAvailable()) {
            return List.of();
        }

        try {
            return recommendationEngine.recommend(context);
        } catch (Exception e) {
            logger.error("Error al generar recomendaciones", e);
            return List.of();
        }
    }

    @Override
    public BudgetForecast forecast(UserContext context) {
        if (!isAvailable()) {
            return createEmptyForecast();
        }

        try {
            return forecastEngine.forecast(context);
        } catch (Exception e) {
            logger.error("Error al generar pronóstico", e);
            return createEmptyForecast();
        }
    }

    @Override
    public List<SearchResult> semanticSearch(String query) {
        return semanticSearch(query, 10);
    }

    @Override
    public List<SearchResult> semanticSearch(String query, int maxResults) {
        if (!isAvailable()) {
            return List.of();
        }

        try {
            return semanticSearchEngine.search(query, maxResults);
        } catch (Exception e) {
            logger.error("Error en búsqueda semántica", e);
            return List.of();
        }
    }

    @Override
    public List<Insight> detectAnomalies() {
        return detectAnomalies(UserContext.builder().build());
    }

    @Override
    public List<Insight> detectAnomalies(UserContext context) {
        if (!isAvailable()) {
            return List.of();
        }

        try {
            return insightEngine.detectAnomalies(context);
        } catch (Exception e) {
            logger.error("Error al detectar anomalías", e);
            return List.of();
        }
    }

    @Override
    public boolean isAvailable() {
        return available && initialized;
    }

    private BudgetForecast createEmptyForecast() {
        return BudgetForecast.builder()
            .predictedTotal(0)
            .lowerBound(0)
            .upperBound(0)
            .variancePercent(0)
            .trendPercent(0)
            .alert(BudgetForecast.BudgetAlert.NONE)
            .build();
    }

    public RecommendationEngine getRecommendationEngine() {
        return recommendationEngine;
    }

    public ForecastEngine getForecastEngine() {
        return forecastEngine;
    }

    public SemanticSearchEngine getSemanticSearchEngine() {
        return semanticSearchEngine;
    }

    public InsightEngine getInsightEngine() {
        return insightEngine;
    }
}