package com.groseries.core.ai.embedding;

import java.util.List;

public interface EmbeddingService {
    float[] embed(String text);
    List<Float> cosineSimilarity(float[] a, float[] b);
    float computeSimilarity(String text1, String text2);
    List<ScoredResult<String>> findMostSimilar(String query, List<String> candidates, int topK);
    boolean isAvailable();

    class ScoredResult<T> {
        private final T item;
        private final float score;

        public ScoredResult(T item, float score) {
            this.item = item;
            this.score = score;
        }

        public T item() { return item; }
        public float score() { return score; }
    }
}