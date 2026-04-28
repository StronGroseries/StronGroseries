package com.groseries.infrastructure.ai.prediction;

import com.groseries.core.ai.prediction.ForecastEngine;
import com.groseries.core.model.BudgetForecast;
import com.groseries.core.model.UserContext;
import com.groseries.core.repository.SpendingRepository;
import com.groseries.infrastructure.ai.SqliteSpendingRepository;

import java.time.YearMonth;
import java.util.*;

public class LocalForecastEngine implements ForecastEngine {
    private final SpendingRepository spendingRepo;
    private final Map<String, BudgetForecast> cache = new HashMap<>();
    private volatile boolean available = true;

    public LocalForecastEngine() {
        this.spendingRepo = new SqliteSpendingRepository();
    }

    @Override
    public BudgetForecast forecast(UserContext context) {
        String cacheKey = context.userId() + "_" + context.analysisEndDate();
        BudgetForecast cached = cache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        YearMonth start = YearMonth.from(context.analysisStartDate());
        YearMonth end = YearMonth.from(context.analysisEndDate());

        Map<YearMonth, Double> monthlySpending = spendingRepo.getMonthlySpending(start, end);
        SpendingRepository.SpendingStats stats = spendingRepo.getStatistics(start, end);

        if (monthlySpending.size() < 2) {
            BudgetForecast fallback = createFallbackForecast(stats, context);
            cache.put(cacheKey, fallback);
            return fallback;
        }

        double predictedTotal = predictNextMonthSpending(context);
        double variancePercent = stats.stdDev() > 0 ? (stats.stdDev() / stats.mean()) * 100 : 0;

        double trendPercent = calculateTrendPercent(monthlySpending);

        BudgetForecast.BudgetAlert alert = determineAlert(predictedTotal, stats.mean(), context.monthlyBudget());

        Map<String, BudgetForecast.CategoryForecast> categoryBreakdown = predictCategoryBreakdown(context);

        BudgetForecast forecast = BudgetForecast.builder()
            .predictedTotal(predictedTotal)
            .lowerBound(predictedTotal * 0.85)
            .upperBound(predictedTotal * 1.15)
            .variancePercent(variancePercent)
            .trendPercent(trendPercent)
            .alert(alert)
            .categoryBreakdown(categoryBreakdown)
            .build();

        cache.put(cacheKey, forecast);
        return forecast;
    }

    @Override
    public double predictNextMonthSpending(UserContext context) {
        YearMonth start = YearMonth.from(context.analysisStartDate());
        YearMonth end = YearMonth.from(context.analysisEndDate());

        Map<YearMonth, Double> monthlySpending = spendingRepo.getMonthlySpending(start, end);

        if (monthlySpending.size() < 3) {
            return monthlySpending.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
        }

        List<Double> values = new ArrayList<>(monthlySpending.values());
        return simpleLinearPredict(values);
    }

    @Override
    public List<Double> getTrend(UserContext context) {
        YearMonth start = YearMonth.from(context.analysisStartDate());
        YearMonth end = YearMonth.from(context.analysisEndDate());

        Map<YearMonth, Double> monthlySpending = spendingRepo.getMonthlySpending(start, end);

        if (monthlySpending.size() < 3) {
            return Collections.emptyList();
        }

        List<Double> values = new ArrayList<>(monthlySpending.values());
        double[] coeffs = linearRegression(values);

        List<Double> trend = new ArrayList<>();
        for (int j = 0; j < values.size(); j++) {
            double predicted = coeffs[0] + coeffs[1] * j;
            trend.add(predicted);
        }
        return trend;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    private double simpleLinearPredict(List<Double> values) {
        double[] coeffs = linearRegression(values);
        return coeffs[0] + coeffs[1] * values.size();
    }

    private double[] linearRegression(List<Double> values) {
        int n = values.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;

        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += values.get(i);
            sumXY += i * values.get(i);
            sumXX += i * i;
        }

        double denom = n * sumXX - sumX * sumX;
        if (Math.abs(denom) < 1e-10) {
            double avg = sumY / n;
            return new double[] { avg, 0 };
        }

        double slope = (n * sumXY - sumX * sumY) / denom;
        double intercept = (sumY - slope * sumX) / n;

        return new double[] { intercept, slope };
    }

    private double calculateTrendPercent(Map<YearMonth, Double> monthlySpending) {
        if (monthlySpending.size() < 2) {
            return 0;
        }

        List<Double> values = new ArrayList<>(monthlySpending.values());
        double[] coeffs = linearRegression(values);
        double slope = coeffs[1];
        double avgValue = values.stream().mapToDouble(Double::doubleValue).average().orElse(1);
        return (slope / avgValue) * 100;
    }

    private BudgetForecast.BudgetAlert determineAlert(double predicted, double average, Double budget) {
        if (budget != null && budget > 0) {
            double percentage = (predicted / budget) * 100;
            if (percentage >= 100) {
                return BudgetForecast.BudgetAlert.CRITICAL;
            } else if (percentage >= 85) {
                return BudgetForecast.BudgetAlert.WARNING;
            }
        }

        if (predicted > average * 1.2) {
            return BudgetForecast.BudgetAlert.WARNING;
        } else if (predicted < average * 0.8) {
            return BudgetForecast.BudgetAlert.ON_TRACK;
        }

        return BudgetForecast.BudgetAlert.NONE;
    }

    private Map<String, BudgetForecast.CategoryForecast> predictCategoryBreakdown(UserContext context) {
        YearMonth currentMonth = YearMonth.now();
        Map<String, Double> currentSpending = spendingRepo.getSpendingByCategory(currentMonth);

        if (currentSpending.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, BudgetForecast.CategoryForecast> predictions = new HashMap<>();
        for (Map.Entry<String, Double> entry : currentSpending.entrySet()) {
            predictions.put(entry.getKey(), new BudgetForecast.CategoryForecast(
                entry.getKey(),
                entry.getValue() * 1.0,
                entry.getValue() * 0.85,
                entry.getValue() * 1.15
            ));
        }

        return predictions;
    }

    private BudgetForecast createFallbackForecast(SpendingRepository.SpendingStats stats, UserContext context) {
        double predicted = stats.mean() > 0 ? stats.mean() : 0;
        BudgetForecast.BudgetAlert alert = BudgetForecast.BudgetAlert.NONE;

        if (context.monthlyBudget() != null && context.monthlyBudget() > 0) {
            double percentage = (predicted / context.monthlyBudget()) * 100;
            if (percentage >= 100) {
                alert = BudgetForecast.BudgetAlert.CRITICAL;
            } else if (percentage >= 85) {
                alert = BudgetForecast.BudgetAlert.WARNING;
            }
        }

        return BudgetForecast.builder()
            .predictedTotal(predicted)
            .lowerBound(predicted * 0.9)
            .upperBound(predicted * 1.1)
            .variancePercent(stats.stdDev() > 0 ? (stats.stdDev() / stats.mean()) * 100 : 0)
            .trendPercent(0)
            .alert(alert)
            .build();
    }

    public void clearCache() {
        cache.clear();
    }
}