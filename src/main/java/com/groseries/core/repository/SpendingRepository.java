package com.groseries.core.repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface SpendingRepository {
    List<SpendingRecord> findByDateRange(YearMonth start, YearMonth end);
    Map<YearMonth, Double> getMonthlySpending(YearMonth start, YearMonth end);
    Map<String, Double> getSpendingByCategory(YearMonth month);
    SpendingStats getStatistics(YearMonth start, YearMonth end);

    class SpendingRecord {
        private YearMonth month;
        private double totalSpent;
        private int transactionCount;

        public SpendingRecord() {}

        public SpendingRecord(YearMonth month, double totalSpent, int transactionCount) {
            this.month = month;
            this.totalSpent = totalSpent;
            this.transactionCount = transactionCount;
        }

        public YearMonth month() { return month; }
        public double totalSpent() { return totalSpent; }
        public int transactionCount() { return transactionCount; }

        public void month(YearMonth month) { this.month = month; }
        public void totalSpent(double totalSpent) { this.totalSpent = totalSpent; }
        public void transactionCount(int transactionCount) { this.transactionCount = transactionCount; }
    }

    class SpendingStats {
        private double mean;
        private double stdDev;
        private double min;
        private double max;
        private double median;
        private double total;

        public SpendingStats() {}

        public SpendingStats(double mean, double stdDev, double min, double max, double median, double total) {
            this.mean = mean;
            this.stdDev = stdDev;
            this.min = min;
            this.max = max;
            this.median = median;
            this.total = total;
        }

        public double mean() { return mean; }
        public double stdDev() { return stdDev; }
        public double min() { return min; }
        public double max() { return max; }
        public double median() { return median; }
        public double total() { return total; }

        public void mean(double mean) { this.mean = mean; }
        public void stdDev(double stdDev) { this.stdDev = stdDev; }
        public void min(double min) { this.min = min; }
        public void max(double max) { this.max = max; }
        public void median(double median) { this.median = median; }
        public void total(double total) { this.total = total; }
    }
}