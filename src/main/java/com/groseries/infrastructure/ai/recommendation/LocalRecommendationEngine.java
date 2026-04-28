package com.groseries.infrastructure.ai.recommendation;

import com.groseries.core.ai.embedding.EmbeddingService;
import com.groseries.infrastructure.ai.embedding.LocalEmbeddingService;
import com.groseries.core.ai.recommendation.RecommendationEngine;
import com.groseries.core.model.ProductSuggestion;
import com.groseries.core.model.UserContext;
import com.groseries.core.repository.PurchaseHistoryRepository;
import com.groseries.infrastructure.ai.SqlitePurchaseHistoryRepository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class LocalRecommendationEngine implements RecommendationEngine {
    private final PurchaseHistoryRepository purchaseRepo;
    private final EmbeddingService embeddingService;
    private final Map<String, List<ProductSuggestion>> cache = new HashMap<>();
    private volatile boolean available = true;

    private static final Map<String, List<String>> CATEGORY_KEYWORDS = new HashMap<>();
    private static final Map<String, List<String>> COMPLEMENTARY_PRODUCTS = new HashMap<>();

    static {
        CATEGORY_KEYWORDS.put("Desayuno", Arrays.asList("leche", "cereal", "huevo", "pan", "cafe", "jalea", "mantequilla", "yogur"));
        CATEGORY_KEYWORDS.put("Frutas", Arrays.asList("manzana", "platano", "naranja", "uva", "fresa", "mango", "papaya", "pina"));
        CATEGORY_KEYWORDS.put("Verduras", Arrays.asList("tomate", "cebolla", "ajo", "pimiento", "lechuga", "zanahoria", "brocoli", "espin"));
        CATEGORY_KEYWORDS.put("Carnes", Arrays.asList("pollo", "res", "cerdo", "costilla", "bistec", "hamburguesa", "salchicha"));
        CATEGORY_KEYWORDS.put("Lacteos", Arrays.asList("leche", "queso", "yogur", "crema", "mantequilla", "leche condensada"));
        CATEGORY_KEYWORDS.put("Bebidas", Arrays.asList("agua", "refresco", "jugo", "cerveza", "vino", "cafe", "te"));
        CATEGORY_KEYWORDS.put("Botanas", Arrays.asList("papa", "cheetos", "doritos", "cacahuate", "almendra", "nuez", "palomitas"));
        CATEGORY_KEYWORDS.put("Limpieza", Arrays.asList("cloro", "detergente", "jabon", "trapeador", "escoba", "esponja", "liquido"));
        CATEGORY_KEYWORDS.put("Cuidado Personal", Arrays.asList("shampoo", "jabon", "pasta dental", "cepillo", "crema", "desodorante"));

        COMPLEMENTARY_PRODUCTS.put("leche", Arrays.asList("cereal", "pan", "cafe", "galletas", "chocolate"));
        COMPLEMENTARY_PRODUCTS.put("cereal", Arrays.asList("leche", "yogur", "fruta", "miel"));
        COMPLEMENTARY_PRODUCTS.put("cafe", Arrays.asList("leche", "azucar", "galletas", "pan"));
        COMPLEMENTARY_PRODUCTS.put("pan", Arrays.asList("mantequilla", "jalea", "huevo", "queso", "jamon"));
        COMPLEMENTARY_PRODUCTS.put("huevo", Arrays.asList("pan", "queso", "jamon", "cebolla", "tomate"));
        COMPLEMENTARY_PRODUCTS.put("pollo", Arrays.asList("arroz", "tomate", "cebolla", "ajo", "limon"));
        COMPLEMENTARY_PRODUCTS.put("arroz", Arrays.asList("pollo", "frijoles", "verduras", "huevo"));
        COMPLEMENTARY_PRODUCTS.put("tomate", Arrays.asList("cebolla", "ajo", "cilantro", "limon", "pollo"));
        COMPLEMENTARY_PRODUCTS.put("refresco", Arrays.asList("papa", "cacahuate", "cacaos", "botana"));
        COMPLEMENTARY_PRODUCTS.put("cerveza", Arrays.asList("papa", "cacahuate", "cacaos", "botana", "limon"));
    }

    public LocalRecommendationEngine() {
        this.purchaseRepo = new SqlitePurchaseHistoryRepository();
        this.embeddingService = LocalEmbeddingService.getInstance();
    }

    @Override
    public List<ProductSuggestion> recommend(UserContext context) {
        String cacheKey = context.userId() + "_" + context.analysisStartDate();
        List<ProductSuggestion> cached = cache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<ProductSuggestion> suggestions = new ArrayList<>();
        suggestions.addAll(recommendReplenishment(context));
        suggestions.addAll(recommendFrequentPairs(context));
        suggestions.addAll(recommendByCategory(context));

        suggestions.sort((a, b) -> Double.compare(b.confidence(), a.confidence()));

        cache.put(cacheKey, suggestions);
        return suggestions;
    }

    @Override
    public List<ProductSuggestion> recommendRelated(Long productId, UserContext context) {
        List<PurchaseHistoryRepository.PurchaseRecord> records = purchaseRepo.findByProductId(productId, context);
        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        PurchaseHistoryRepository.PurchaseRecord mainProduct = records.get(0);
        List<ProductSuggestion> suggestions = new ArrayList<>();

        List<PurchaseHistoryRepository.PurchaseRecord> allPurchases = purchaseRepo.findByDateRange(context);
        Map<Long, Long> coPurchaseCounts = new HashMap<>();
        Map<Long, Set<String>> productNames = new HashMap<>();

        for (PurchaseHistoryRepository.PurchaseRecord record : allPurchases) {
            if (!record.productId().equals(productId)) {
                coPurchaseCounts.merge(record.productId(), 1L, Long::sum);
                productNames.computeIfAbsent(record.productId(), k -> new HashSet<>()).add(record.productName());
            }
        }

        for (Map.Entry<Long, Long> entry : coPurchaseCounts.entrySet()) {
            if (entry.getValue() >= 2) {
                String name = productNames.get(entry.getKey()).stream().findFirst().orElse("");
                suggestions.add(ProductSuggestion.builder()
                    .productId(String.valueOf(entry.getKey()))
                    .productName(name)
                    .category(mainProduct.category())
                    .confidence(Math.min(entry.getValue() * 0.2, 0.95))
                    .reason("Frecuentemente comprado junto con " + mainProduct.productName())
                    .type(ProductSuggestion.SuggestionType.RELATED_PRODUCT)
                    .build());
            }
        }

        suggestions.sort((a, b) -> Double.compare(b.confidence(), a.confidence()));
        return suggestions;
    }

    @Override
    public List<ProductSuggestion> recommendReplenishment(UserContext context) {
        List<PurchaseHistoryRepository.PurchaseRecord> frequentPurchases = purchaseRepo.findFrequentPurchases(context, 2);
        LocalDate today = LocalDate.now();
        List<ProductSuggestion> suggestions = new ArrayList<>();

        for (PurchaseHistoryRepository.PurchaseRecord record : frequentPurchases) {
            long daysSinceLastPurchase = ChronoUnit.DAYS.between(record.purchaseMonth().atDay(1), today);
            int avgPurchaseIntervalDays = 30;

            if (daysSinceLastPurchase > avgPurchaseIntervalDays) {
                double urgency = Math.min(daysSinceLastPurchase / (double) avgPurchaseIntervalDays, 1.5);
                suggestions.add(ProductSuggestion.builder()
                    .productId(String.valueOf(record.productId()))
                    .productName(record.productName())
                    .category(record.category())
                    .confidence(urgency)
                    .reason("Comprado frecuentemente - ultima compra hace " + daysSinceLastPurchase + " dias")
                    .type(ProductSuggestion.SuggestionType.REPLENISHMENT)
                    .build());
            }
        }

        return suggestions;
    }

    private List<ProductSuggestion> recommendFrequentPairs(UserContext context) {
        List<PurchaseHistoryRepository.PurchaseRecord> allPurchases = purchaseRepo.findByDateRange(context);
        Map<String, Map<String, Integer>> coPurchaseMatrix = new HashMap<>();

        Map<Long, YearMonth> productLastMonth = new HashMap<>();
        for (PurchaseHistoryRepository.PurchaseRecord record : allPurchases) {
            productLastMonth.merge(record.productId(), record.purchaseMonth(), (a, b) -> a.isAfter(b) ? a : b);
        }

        for (PurchaseHistoryRepository.PurchaseRecord record : allPurchases) {
            String productKey = record.productId() + "|" + record.productName();
            coPurchaseMatrix.computeIfAbsent(productKey, k -> new HashMap<>());
        }

        List<ProductSuggestion> suggestions = new ArrayList<>();
        for (Map.Entry<String, Map<String, Integer>> entry : coPurchaseMatrix.entrySet()) {
            String[] parts = entry.getKey().split("\\|");
            if (parts.length < 2) continue;

            for (Map.Entry<String, Integer> coEntry : entry.getValue().entrySet()) {
                if (coEntry.getValue() >= 3) {
                    String relatedProductName = coEntry.getKey();
                    float similarity = embeddingService.computeSimilarity(parts[1], relatedProductName);
                    if (similarity > 0.3) {
                        suggestions.add(ProductSuggestion.builder()
                            .productId("")
                            .productName(relatedProductName)
                            .category("")
                            .confidence(Math.min(coEntry.getValue() * 0.15, 0.8))
                            .reason("Frecuentemente comprado junto con " + parts[1])
                            .type(ProductSuggestion.SuggestionType.BUNDLE)
                            .build());
                    }
                }
            }
        }

        return suggestions;
    }

    private List<ProductSuggestion> recommendByCategory(UserContext context) {
        List<PurchaseHistoryRepository.PurchaseRecord> purchases = purchaseRepo.findByDateRange(context);
        Map<String, Long> categoryFrequency = new HashMap<>();
        for (PurchaseHistoryRepository.PurchaseRecord record : purchases) {
            String cat = record.category();
            if (cat != null) {
                categoryFrequency.merge(cat, 1L, Long::sum);
            }
        }

        List<ProductSuggestion> suggestions = new ArrayList<>();
        String topCategory = "";
        long maxCount = 0;
        for (Map.Entry<String, Long> entry : categoryFrequency.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                topCategory = entry.getKey();
            }
        }

        List<String> keywords = CATEGORY_KEYWORDS.getOrDefault(topCategory, Collections.emptyList());
        for (String keyword : keywords) {
            List<EmbeddingService.ScoredResult<String>> similar = embeddingService.findMostSimilar(
                keyword, Arrays.asList("leche", "pan", "huevo", "arroz", "pollo", "verduras"), 3);
            for (EmbeddingService.ScoredResult<String> result : similar) {
                if (result.score() > 0.5) {
                    suggestions.add(ProductSuggestion.builder()
                        .productId("")
                        .productName(result.item())
                        .category(topCategory)
                        .confidence(result.score() * 0.6)
                        .reason("Popular en categoria " + topCategory)
                        .type(ProductSuggestion.SuggestionType.FREQUENT_PURCHASE)
                        .build());
                }
            }
        }

        return suggestions;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    public void clearCache() {
        cache.clear();
    }
}