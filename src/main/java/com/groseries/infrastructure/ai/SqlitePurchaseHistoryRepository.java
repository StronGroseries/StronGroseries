package com.groseries.infrastructure.ai;

import com.groseries.core.model.UserContext;
import com.groseries.core.repository.PurchaseHistoryRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SqlitePurchaseHistoryRepository implements PurchaseHistoryRepository {

    @Override
    public List<PurchaseRecord> findByDateRange(UserContext context) {
        String sql = "SELECT p.id as product_id, p.name as product_name, p.category, " +
                     "gl.store_id, gi.price_at_purchase, gi.quantity, gl.month " +
                     "FROM grocery_items gi " +
                     "JOIN grocery_lists gl ON gi.grocery_list_id = gl.id " +
                     "JOIN products p ON gi.product_id = p.id " +
                     "WHERE gl.completed = 1 " +
                     "AND gl.month >= ? AND gl.month <= ? " +
                     "ORDER BY gl.month DESC";

        List<PurchaseRecord> records = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, context.analysisStartDate().toString().substring(0, 7));
            pstmt.setString(2, context.analysisEndDate().toString().substring(0, 7));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener historial de compras", e);
        }
        return records;
    }

    @Override
    public List<PurchaseRecord> findFrequentPurchases(UserContext context, int minFrequency) {
        String sql = "SELECT p.id as product_id, p.name as product_name, p.category, " +
                     "gl.store_id, gi.price_at_purchase, gi.quantity, gl.month, " +
                     "COUNT(*) as purchase_count " +
                     "FROM grocery_items gi " +
                     "JOIN grocery_lists gl ON gi.grocery_list_id = gl.id " +
                     "JOIN products p ON gi.product_id = p.id " +
                     "WHERE gl.completed = 1 " +
                     "AND gl.month >= ? AND gl.month <= ? " +
                     "GROUP BY p.id " +
                     "HAVING COUNT(*) >= ? " +
                     "ORDER BY purchase_count DESC";

        List<PurchaseRecord> records = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, context.analysisStartDate().toString().substring(0, 7));
            pstmt.setString(2, context.analysisEndDate().toString().substring(0, 7));
            pstmt.setInt(3, minFrequency);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener compras frecuentes", e);
        }
        return records;
    }

    @Override
    public Map<Long, Long> countPurchasesByProduct(UserContext context) {
        String sql = "SELECT gi.product_id, COUNT(*) as count " +
                     "FROM grocery_items gi " +
                     "JOIN grocery_lists gl ON gi.grocery_list_id = gl.id " +
                     "WHERE gl.completed = 1 " +
                     "AND gl.month >= ? AND gl.month <= ? " +
                     "GROUP BY gi.product_id";

        Map<Long, Long> counts = new HashMap<>();
        try (PreparedStatement pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, context.analysisStartDate().toString().substring(0, 7));
            pstmt.setString(2, context.analysisEndDate().toString().substring(0, 7));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    counts.put(rs.getLong("product_id"), rs.getLong("count"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar compras por producto", e);
        }
        return counts;
    }

    @Override
    public List<PurchaseRecord> findByProductId(Long productId, UserContext context) {
        String sql = "SELECT p.id as product_id, p.name as product_name, p.category, " +
                     "gl.store_id, gi.price_at_purchase, gi.quantity, gl.month " +
                     "FROM grocery_items gi " +
                     "JOIN grocery_lists gl ON gi.grocery_list_id = gl.id " +
                     "JOIN products p ON gi.product_id = p.id " +
                     "WHERE gl.completed = 1 AND gi.product_id = ? " +
                     "AND gl.month >= ? AND gl.month <= ? " +
                     "ORDER BY gl.month DESC";

        List<PurchaseRecord> records = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, productId);
            pstmt.setString(2, context.analysisStartDate().toString().substring(0, 7));
            pstmt.setString(3, context.analysisEndDate().toString().substring(0, 7));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener compras por producto", e);
        }
        return records;
    }

    private PurchaseRecord mapResultSetToRecord(ResultSet rs) throws SQLException {
        String monthStr = rs.getString("month");
        YearMonth month = YearMonth.parse(monthStr.length() > 7 ? monthStr.substring(0, 7) : monthStr);
        return new PurchaseRecord(
            rs.getLong("product_id"),
            rs.getString("product_name"),
            rs.getString("category"),
            rs.getLong("store_id"),
            rs.getDouble("price_at_purchase"),
            rs.getInt("quantity"),
            month
        );
    }
}