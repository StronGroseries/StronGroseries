package com.groseries.infrastructure.ai.embedding;

import com.groseries.core.ai.embedding.EmbeddingService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class LocalEmbeddingService implements EmbeddingService {
    private static LocalEmbeddingService instance;
    private final Map<String, float[]> cache = new ConcurrentHashMap<>();
    private volatile boolean available = true;

    private static final Set<String> STOP_WORDS = Set.of(
        "el", "la", "los", "las", "un", "una", "de", "del", "a", "en", "y", "o",
        "que", "es", "por", "para", "con", "sin", "sobre", "entre", "al", "lo"
    );

    private LocalEmbeddingService() {}

    public static synchronized LocalEmbeddingService getInstance() {
        if (instance == null) {
            instance = new LocalEmbeddingService();
        }
        return instance;
    }

    @Override
    public float[] embed(String text) {
        if (text == null || text.isBlank()) {
            return new float[0];
        }

        String normalized = text.toLowerCase().trim();
        return cache.computeIfAbsent(normalized, this::computeEmbedding);
    }

    private float[] computeEmbedding(String text) {
        String[] tokens = tokenize(text);
        if (tokens.length == 0) {
            return new float[0];
        }

        Map<String, Integer> tokenFreq = new HashMap<>();
        for (String token : tokens) {
            if (token.length() > 1 && !STOP_WORDS.contains(token)) {
                tokenFreq.merge(token, 1, Integer::sum);
            }
        }

        int size = Math.max(tokenFreq.size(), 32);
        float[] embedding = new float[size];
        int i = 0;
        for (Map.Entry<String, Integer> entry : tokenFreq.entrySet()) {
            if (i >= size) break;
            double idf = Math.log(1 + 100.0 / (entry.getValue() + 1));
            float weight = (float) (entry.getValue() * idf);
            embedding[i++] = weight;
        }

        normalize(embedding);
        return embedding;
    }

    private String[] tokenize(String text) {
        return text.toLowerCase()
            .replaceAll("[^a-záéíóúñü\\s]", " ")
            .trim()
            .split("\\s+");
    }

    @Override
    public List<Float> cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length) {
            int maxLen = Math.max(a.length, b.length);
            float[] aPadded = pad(a, maxLen);
            float[] bPadded = pad(b, maxLen);
            return cosineSimilarity(aPadded, bPadded);
        }

        float dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        float denom = (float) (Math.sqrt(normA) * Math.sqrt(normB) + 1e-10);
        return List.of(dot / denom);
    }

    @Override
    public float computeSimilarity(String text1, String text2) {
        float[] emb1 = embed(text1);
        float[] emb2 = embed(text2);
        List<Float> sim = cosineSimilarity(emb1, emb2);
        return sim.isEmpty() ? 0f : sim.get(0);
    }

    @Override
    public List<ScoredResult<String>> findMostSimilar(String query, List<String> candidates, int topK) {
        if (candidates.isEmpty()) {
            return List.of();
        }

        float[] queryEmb = embed(query);
        return candidates.stream()
            .map(candidate -> {
                float[] candEmb = embed(candidate);
                float sim = cosineSimilarity(queryEmb, candEmb).get(0);
                return new ScoredResult<>(candidate, sim);
            })
            .sorted((a, b) -> Float.compare(b.score(), a.score()))
            .limit(topK)
            .collect(Collectors.toList());
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    private void normalize(float[] vector) {
        float norm = 0;
        for (float v : vector) {
            norm += v * v;
        }
        norm = (float) Math.sqrt(norm) + 1e-10f;
        if (norm > 0) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] /= norm;
            }
        }
    }

    private float[] pad(float[] arr, int size) {
        float[] result = new float[size];
        System.arraycopy(arr, 0, result, 0, Math.min(arr.length, size));
        return result;
    }

    public void clearCache() {
        cache.clear();
    }
}