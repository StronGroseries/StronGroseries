package com.groseries.infrastructure.ai;

import com.groseries.core.repository.SpendingRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.*;

public class SqliteSpendingRepository implements SpendingRepository {

    @Override
    public List<SpendingRecord> findByDateRange(YearMonth start, YearMonth end) {
        String sql = "SELECT gl.month, SUM(gi.price_at_purchase * gi.quantity) as total, " +
                     "COUNT(*) as transaction_count " +
                     "FROM grocery_items gi " +
                     "JOIN grocery_lists gl ON gi.grocery_list_id = gl.id " +
                     "WHERE gl.completed = 1 AND gl.month >= ? AND gl.month <= ? " +
                     "GROUP BY gl.month ORDER BY gl.month";

        List<SpendingRecord> records = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, start.toString());
            pstmt.setString(2, end.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(new SpendingRecord(
                        YearMonth.parse(rs.getString("month")),
                        rs.getDouble("total"),
                        rs.getInt("transaction_count")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener gastos por rango", e);
        }
        return records;
    }

    @Override
    public Map<YearMonth, Double> getMonthlySpending(YearMonth start, YearMonth end) {
        String sql = "SELECT gl.month, SUM(gi.price_at_purchase * gi.quantity) as total " +
                     "FROM grocery_items gi " +
                     "JOIN grocery_lists gl ON gi.grocery_list_id = gl.id " +
                     "WHERE gl.completed = 1 AND gl.month >= ? AND gl.month <= ? " +
                     "GROUP BY gl.month ORDER BY gl.month";

        Map<YearMonth, Double> spending = new LinkedHashMap<>();
        try (PreparedStatement pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, start.toString());
            pstmt.setString(2, end.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    spending.put(YearMonth.parse(rs.getString("month")), rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener gasto mensual", e);
        }
        return spending;
    }

    @Override
    public Map<String, Double> getSpendingByCategory(YearMonth month) {
        String sql = "SELECT p.category, SUM(gi.price_at_purchase * gi.quantity) as total " +
                     "FROM grocery_items gi " +
                     "JOIN grocery_lists gl ON gi.grocery_list_id = gl.id " +
                     "JOIN products p ON gi.product_id = p.id " +
                     "WHERE gl.completed = 1 AND gl.month = ? " +
                     "GROUP BY p.category ORDER BY total DESC";

        Map<String, Double> spending = new HashMap<>();
        try (PreparedStatement pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, month.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String category = rs.getString("category");
                    if (category != null && !category.isEmpty()) {
                        spending.put(category, rs.getDouble("total"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener gasto por categoria", e);
        }
        return spending;
    }

    @Override
    public SpendingStats getStatistics(YearMonth start, YearMonth end) {
        Map<YearMonth, Double> monthlySpending = getMonthlySpending(start, end);
        List<Double> values = new ArrayList<>(monthlySpending.values());

        if (values.isEmpty()) {
            return new SpendingStats(0, 0, 0, 0, 0, 0);
        }

        double total = 0;
        for (Double v : values) { total += v; }
        double mean = total / values.size();

        double variance = 0;
        for (Double v : values) { variance += Math.pow(v - mean, 2); }
        variance /= values.size();
        double stdDev = Math.sqrt(variance);

        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        double median = values.size() % 2 == 0
            ? (sorted.get(values.size() / 2 - 1) + sorted.get(values.size() / 2)) / 2
            : sorted.get(values.size() / 2);

        double min = sorted.get(0);
        double max = sorted.get(sorted.size() - 1);

        return new SpendingStats(mean, stdDev, min, max, median, total);
    }
}