package com.groseries.infrastructure.ai.anomaly;

import com.groseries.core.ai.anomaly.InsightEngine;
import com.groseries.core.model.Insight;
import com.groseries.core.model.UserContext;
import com.groseries.core.repository.PurchaseHistoryRepository;
import com.groseries.core.repository.SpendingRepository;
import com.groseries.infrastructure.ai.SqlitePurchaseHistoryRepository;
import com.groseries.infrastructure.ai.SqliteSpendingRepository;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class LocalInsightEngine implements InsightEngine {
    private final PurchaseHistoryRepository purchaseRepo;
    private final SpendingRepository spendingRepo;
    private final Map<String, List<Insight>> cache = new HashMap<>();
    private volatile boolean available = true;

    public LocalInsightEngine() {
        this.purchaseRepo = new SqlitePurchaseHistoryRepository();
        this.spendingRepo = new SqliteSpendingRepository();
    }

    @Override
    public List<Insight> detectAnomalies(UserContext context) {
        String cacheKey = context.userId() + "_" + context.analysisEndDate();
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }

        List<Insight> allInsights = new ArrayList<>();
        allInsights.addAll(detectPriceAnomalies(context));
        allInsights.addAll(detectSpendingAnomalies(context));
        allInsights.addAll(detectDuplicatePurchases(context));
        allInsights.addAll(detectHabitChanges(context));

        allInsights.sort((a, b) -> Double.compare(b.severity(), a.severity()));
        cache.put(cacheKey, allInsights);
        return allInsights;
    }

    @Override
    public List<Insight> detectPriceAnomalies(UserContext context) {
        List<PurchaseHistoryRepository.PurchaseRecord> purchases = purchaseRepo.findByDateRange(context);
        Map<Long, List<Double>> priceByProduct = new HashMap<>();

        for (PurchaseHistoryRepository.PurchaseRecord record : purchases) {
            if (record.price() > 0) {
                priceByProduct.computeIfAbsent(record.productId(), k -> new ArrayList<>()).add(record.price());
            }
        }

        List<Insight> anomalies = new ArrayList<>();
        for (Map.Entry<Long, List<Double>> entry : priceByProduct.entrySet()) {
            List<Double> prices = entry.getValue();
            if (prices.size() < 3) continue;

            double mean = 0;
            for (Double p : prices) { mean += p; }
            mean /= prices.size();

            double variance = 0;
            for (Double p : prices) { variance += Math.pow(p - mean, 2); }
            variance /= prices.size();
            double stdDev = Math.sqrt(variance);

            for (int i = 0; i < prices.size(); i++) {
                double price = prices.get(i);
                double zScore = (price - mean) / (stdDev + 1e-10);

                if (Math.abs(zScore) > 2.0) {
                    String severityLabel = Math.abs(zScore) > 3.0 ? "Critico" : "Moderado";
                    PurchaseHistoryRepository.PurchaseRecord record = findRecordByPrice(purchases, entry.getKey(), price);

                    anomalies.add(Insight.builder()
                        .id(UUID.randomUUID().toString())
                        .type(Insight.InsightType.ANOMALY_PRICE)
                        .title("Precio atipico detectado: " + severityLabel)
                        .description(String.format("Precio $%.2f varia %.1f%% del promedio $%.2f para este producto",
                            price, zScore * 100 / Math.max(mean, 1), mean))
                        .severity(Math.min(Math.abs(zScore) / 3.0, 1.0))
                        .entityId(String.valueOf(entry.getKey()))
                        .entityName(record != null ? record.productName() : "Producto #" + entry.getKey())
                        .details(new HashMap<>())
                        .build());
                    break;
                }
            }
        }

        return anomalies;
    }

    @Override
    public List<Insight> detectSpendingAnomalies(UserContext context) {
        YearMonth start = YearMonth.from(context.analysisStartDate());
        YearMonth end = YearMonth.from(context.analysisEndDate());
        SpendingRepository.SpendingStats stats = spendingRepo.getStatistics(start, end);

        if (stats.stdDev() == 0) {
            return Collections.emptyList();
        }

        Map<YearMonth, Double> monthlySpending = spendingRepo.getMonthlySpending(start, end);
        List<Insight> anomalies = new ArrayList<>();

        for (Map.Entry<YearMonth, Double> entry : monthlySpending.entrySet()) {
            double spending = entry.getValue();
            double zScore = (spending - stats.mean()) / (stats.stdDev() + 1e-10);

            if (zScore > 1.5 || zScore < -1.0) {
                String direction = zScore > 0 ? "supera" : "esta muy por debajo";
                anomalies.add(Insight.builder()
                    .id(UUID.randomUUID().toString())
                    .type(Insight.InsightType.ANOMALY_SPENDING)
                    .title("Gasto inusual en " + entry.getKey())
                    .description(String.format("Gasto de $%.2f %s el promedio de $%.2f",
                        spending, direction, stats.mean()))
                    .severity(Math.min(Math.abs(zScore) / 3.0, 1.0))
                    .entityId(entry.getKey().toString())
                    .entityName("Mes " + entry.getKey())
                    .details(new HashMap<>())
                    .build());
            }
        }

        return anomalies;
    }

    @Override
    public List<Insight> detectDuplicatePurchases(UserContext context) {
        List<PurchaseHistoryRepository.PurchaseRecord> purchases = purchaseRepo.findByDateRange(context);
        Map<String, List<PurchaseHistoryRepository.PurchaseRecord>> byProductMonth = new HashMap<>();

        for (PurchaseHistoryRepository.PurchaseRecord record : purchases) {
            String key = record.productId() + "_" + record.purchaseMonth();
            byProductMonth.computeIfAbsent(key, k -> new ArrayList<>()).add(record);
        }

        List<Insight> duplicates = new ArrayList<>();
        for (Map.Entry<String, List<PurchaseHistoryRepository.PurchaseRecord>> entry : byProductMonth.entrySet()) {
            List<PurchaseHistoryRepository.PurchaseRecord> records = entry.getValue();
            if (records.size() > 1) {
                double totalQuantity = records.stream().mapToInt(PurchaseHistoryRepository.PurchaseRecord::quantity).sum();
                double avgPrice = records.stream().mapToDouble(PurchaseHistoryRepository.PurchaseRecord::price).average().orElse(0);

                duplicates.add(Insight.builder()
                    .id(UUID.randomUUID().toString())
                    .type(Insight.InsightType.DUPLICATE_PURCHASE)
                    .title("Posible compra duplicada")
                    .description(String.format("%d compras del mismo producto en %s (total: %d unidades)",
                        records.size(), records.get(0).purchaseMonth(), (int) totalQuantity))
                    .severity(0.6)
                    .entityId(String.valueOf(records.get(0).productId()))
                    .entityName(records.get(0).productName())
                    .details(new HashMap<>())
                    .build());
            }
        }

        return duplicates;
    }

    @Override
    public List<Insight> detectHabitChanges(UserContext context) {
        List<PurchaseHistoryRepository.PurchaseRecord> purchases = purchaseRepo.findByDateRange(context);
        Map<Long, Map<YearMonth, Long>> productPurchaseFreq = new HashMap<>();

        for (PurchaseHistoryRepository.PurchaseRecord record : purchases) {
            productPurchaseFreq
                .computeIfAbsent(record.productId(), k -> new HashMap<>())
                .merge(record.purchaseMonth(), 1L, Long::sum);
        }

        List<Insight> changes = new ArrayList<>();
        for (Map.Entry<Long, Map<YearMonth, Long>> entry : productPurchaseFreq.entrySet()) {
            Map<YearMonth, Long> months = entry.getValue();
            if (months.size() < 3) continue;

            List<YearMonth> sortedMonths = new ArrayList<>(months.keySet());
            Collections.sort(sortedMonths);
            int midPoint = sortedMonths.size() / 2;

            double firstHalfAvg = 0;
            for (int i = 0; i < midPoint; i++) {
                firstHalfAvg += months.get(sortedMonths.get(i));
            }
            firstHalfAvg /= midPoint;

            double secondHalfAvg = 0;
            for (int i = midPoint; i < sortedMonths.size(); i++) {
                secondHalfAvg += months.get(sortedMonths.get(i));
            }
            secondHalfAvg /= (sortedMonths.size() - midPoint);

            if (firstHalfAvg > 0 && secondHalfAvg > 0) {
                double changePercent = Math.abs((secondHalfAvg - firstHalfAvg) / firstHalfAvg) * 100;

                if (changePercent > 50) {
                    String direction = secondHalfAvg > firstHalfAvg ? "aumento" : "disminucion";
                    changes.add(Insight.builder()
                        .id(UUID.randomUUID().toString())
                        .type(Insight.InsightType.HABIT_CHANGE)
                        .title("Cambio en habito de compra")
                        .description(String.format("%s ha %s de %.0f%% en frecuencia de compra",
                            "Producto #" + entry.getKey(), direction, changePercent))
                        .severity(Math.min(changePercent / 100.0, 0.9))
                        .entityId(String.valueOf(entry.getKey()))
                        .entityName("Producto #" + entry.getKey())
                        .details(new HashMap<>())
                        .build());
                }
            }
        }

        return changes;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    private PurchaseHistoryRepository.PurchaseRecord findRecordByPrice(
            List<PurchaseHistoryRepository.PurchaseRecord> purchases, Long productId, double price) {
        for (PurchaseHistoryRepository.PurchaseRecord r : purchases) {
            if (r.productId().equals(productId) && Math.abs(r.price() - price) < 0.01) {
                return r;
            }
        }
        return null;
    }

    public void clearCache() {
        cache.clear();
    }
}