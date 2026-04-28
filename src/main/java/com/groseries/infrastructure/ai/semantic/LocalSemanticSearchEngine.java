package com.groseries.infrastructure.ai.semantic;

import com.groseries.core.ai.embedding.EmbeddingService;
import com.groseries.infrastructure.ai.embedding.LocalEmbeddingService;
import com.groseries.core.ai.semantic.SemanticSearchEngine;
import com.groseries.core.model.SearchResult;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class LocalSemanticSearchEngine implements SemanticSearchEngine {
    private final EmbeddingService embeddingService;
    private final Map<Long, ProductDoc> productIndex = new ConcurrentHashMap<>();
    private volatile boolean available = true;
    private volatile boolean indexed = false;

    private static final Map<String, List<String>> INTENT_PATTERNS = new HashMap<>();
    static {
        INTENT_PATTERNS.put("desayuno", Arrays.asList("huevo", "pan", "leche", "cereal", "cafe", "yogur", "fruta", "jugo", "mantequilla", "jalea"));
        INTENT_PATTERNS.put("almuerzo", Arrays.asList("pollo", "arroz", "verduras", "carne", "sopa", "ensalada", "frijoles", "tortilla"));
        INTENT_PATTERNS.put("cena", Arrays.asList("pollo", "pescado", "arroz", "verduras", "pasta", "sopa", "ensalada"));
        INTENT_PATTERNS.put("snacks", Arrays.asList("papa", "cacahuate", "almendra", "botana", "galletas", "dulces", "chocolate"));
        INTENT_PATTERNS.put("saludable", Arrays.asList("fruta", "verdura", "yogur", "ensalada", "agua", "brocoli", "espin", "zanahoria"));
        INTENT_PATTERNS.put("limpieza", Arrays.asList("cloro", "detergente", "jabon", "trapeador", "esponja", "liquido", "limpiador"));
        INTENT_PATTERNS.put("bebida", Arrays.asList("agua", "refresco", "jugo", "cerveza", "vino", "cafe", "te", "leche"));
        INTENT_PATTERNS.put("postre", Arrays.asList("helado", "galletas", "chocolate", "dulces", "pastel", "flan", "fruta"));
        INTENT_PATTERNS.put("casa", Arrays.asList("detergente", "cloro", "jabon", "esponja", "trapeador", "bolsa", "papel"));
        INTENT_PATTERNS.put("mascota", Arrays.asList("comida para perro", "comida para gato", "arena", "premio", "hueso"));
    }

    public LocalSemanticSearchEngine() {
        this.embeddingService = LocalEmbeddingService.getInstance();
    }

    @Override
    public List<SearchResult> search(String query, int maxResults) {
        if (!indexed) {
            indexProducts();
        }

        if (productIndex.isEmpty()) {
            return Collections.emptyList();
        }

        String normalizedQuery = query.toLowerCase().trim();
        if (normalizedQuery.length() < 2) {
            return Collections.emptyList();
        }

        boolean queryHasIntent = INTENT_PATTERNS.keySet().stream()
            .anyMatch(normalizedQuery::contains);
        boolean hasExpandedTerms = expandQuery(normalizedQuery).size() > 1;

        List<ProductDoc> candidates = new ArrayList<>(productIndex.values());

        List<SearchResult> results = candidates.stream()
            .map(product -> {
                float score = computeSearchScore(normalizedQuery, expandQuery(normalizedQuery), product);
                return new AbstractMap.SimpleEntry<>(product, score);
            })
            .filter(e -> e.getValue() > 0.5)
            .sorted((a, b) -> Float.compare(b.getValue(), a.getValue()))
            .limit(maxResults)
            .map(e -> toSearchResult(e.getKey(), e.getValue(), normalizedQuery))
            .collect(Collectors.toList());

        return results;
    }

    @Override
    public void indexProducts() {
        String sql = "SELECT p.id, p.name, p.category, " +
                    "(SELECT pp2.price FROM product_prices pp2 WHERE pp2.product_id = p.id ORDER BY pp2.effective_date DESC LIMIT 1) as price, " +
                    "p.store_id, s.name as store_name FROM products p " +
                    "LEFT JOIN stores s ON p.store_id = s.id";

        try (Statement stmt = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ProductDoc doc = new ProductDoc(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getLong("store_id"),
                    rs.getString("store_name")
                );
                productIndex.put(doc.id(), doc);
            }
            indexed = true;
        } catch (SQLException e) {
            throw new RuntimeException("Error al indexar productos", e);
        }
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    private List<String> expandQuery(String query) {
        List<String> terms = new ArrayList<>();
        terms.add(query);

        for (Map.Entry<String, List<String>> entry : INTENT_PATTERNS.entrySet()) {
            if (query.contains(entry.getKey())) {
                terms.addAll(entry.getValue());
            }
        }

        return terms.stream().distinct().collect(Collectors.toList());
    }

    private float computeSearchScore(String query, List<String> expandedTerms, ProductDoc product) {
        String productName = product.name().toLowerCase();
        String productCategory = product.category() != null ? product.category().toLowerCase() : "";

        boolean nameContainsQuery = productName.contains(query);
        boolean categoryContainsQuery = productCategory.contains(query);

        boolean anyExpandedMatch = expandedTerms.stream()
            .anyMatch(term -> productName.contains(term) || productCategory.contains(term));

        if (!nameContainsQuery && !categoryContainsQuery && !anyExpandedMatch) {
            return 0f;
        }

        float nameScore = embeddingService.computeSimilarity(query, product.name());

        float categoryScore = 0;
        if (product.category() != null) {
            categoryScore = (float) (embeddingService.computeSimilarity(query, product.category()) * 0.6);
        }

        float finalScore = nameScore * 0.6f + categoryScore * 0.4f;
        return Math.min(finalScore, 1.0f);
    }

    private SearchResult toSearchResult(ProductDoc product, float score, String query) {
        String matchedOn = product.name().toLowerCase().contains(query.toLowerCase()) ? "nombre" : "categoria";

        return SearchResult.builder()
            .productId(String.valueOf(product.id()))
            .productName(product.name())
            .category(product.category())
            .relevanceScore(score)
            .matchedOn(matchedOn)
            .price(product.price())
            .storeId(product.storeName() != null ? product.storeName() : "N/A")
            .build();
    }

    public void reindex() {
        indexed = false;
        productIndex.clear();
        indexProducts();
    }

    public static class ProductDoc {
        private final Long id;
        private final String name;
        private final String category;
        private final double price;
        private final Long storeId;
        private final String storeName;

        public ProductDoc(Long id, String name, String category, double price, Long storeId, String storeName) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.storeId = storeId;
            this.storeName = storeName;
        }

        public Long id() { return id; }
        public String name() { return name; }
        public String category() { return category; }
        public double price() { return price; }
        public Long storeId() { return storeId; }
        public String storeName() { return storeName; }
    }
}