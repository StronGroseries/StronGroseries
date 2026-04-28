package com.groseries.infrastructure.repository;

import com.groseries.domain.entity.GroceryItem;
import com.groseries.domain.repository.GroceryItemRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteGroceryItemRepository implements GroceryItemRepository {

    @Override
    public List<GroceryItem> findByGroceryListId(Long groceryListId) {
        String sql = "SELECT * FROM grocery_items WHERE grocery_list_id = ? ORDER BY created_at";
        List<GroceryItem> items = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, groceryListId);
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener items", e);
        }
        return items;
    }

    @Override
    public Optional<GroceryItem> findById(Long id) {
        String sql = "SELECT * FROM grocery_items WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener item por id", e);
        }
        return Optional.empty();
    }

    @Override
    public GroceryItem save(GroceryItem item) {
        if (item.getId() == null) {
            return insert(item);
        } else {
            return update(item);
        }
    }

    private GroceryItem insert(GroceryItem item) {
        String sql = "INSERT INTO grocery_items (grocery_list_id, product_id, product_name, unit, quantity, price_at_purchase, checked) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, item.getGroceryListId());
            pstmt.setLong(2, item.getProductId());
            pstmt.setString(3, item.getProductName());
            pstmt.setString(4, item.getUnit());
            pstmt.setInt(5, item.getQuantity());
            pstmt.setDouble(6, item.getPriceAtPurchase() != null ? item.getPriceAtPurchase().doubleValue() : 0);
            pstmt.setInt(7, item.isChecked() ? 1 : 0);
            pstmt.executeUpdate();
            try (var rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    item.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar item", e);
        }
        return item;
    }

    private GroceryItem update(GroceryItem item) {
        String sql = "UPDATE grocery_items SET quantity = ?, price_at_purchase = ?, checked = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setInt(1, item.getQuantity());
            pstmt.setDouble(2, item.getPriceAtPurchase() != null ? item.getPriceAtPurchase().doubleValue() : 0);
            pstmt.setInt(3, item.isChecked() ? 1 : 0);
            pstmt.setLong(4, item.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar item", e);
        }
        return item;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM grocery_items WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar item", e);
        }
    }

    @Override
    public void deleteByGroceryListId(Long groceryListId) {
        String sql = "DELETE FROM grocery_items WHERE grocery_list_id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, groceryListId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar items por lista", e);
        }
    }

    @Override
    public int countByProductId(Long productId) {
        String sql = "SELECT COUNT(*) FROM grocery_items WHERE product_id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, productId);
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar items por producto", e);
        }
        return 0;
    }

    @Override
    public List<Long> findStoreIdsByProductId(Long productId) {
        String sql = "SELECT DISTINCT gl.store_id FROM grocery_items gi " +
                    "JOIN grocery_lists gl ON gi.grocery_list_id = gl.id " +
                    "WHERE gi.product_id = ?";
        List<Long> storeIds = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, productId);
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    storeIds.add(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener tiendas por producto", e);
        }
        return storeIds;
    }

    private GroceryItem mapResultSetToEntity(ResultSet rs) throws SQLException {
        GroceryItem item = new GroceryItem();
        item.setId(rs.getLong("id"));
        item.setGroceryListId(rs.getLong("grocery_list_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setUnit(rs.getString("unit"));
        item.setQuantity(rs.getInt("quantity"));
        double price = rs.getDouble("price_at_purchase");
        item.setPriceAtPurchase(price > 0 ? BigDecimal.valueOf(price) : null);
        item.setChecked(rs.getInt("checked") == 1);
        return item;
    }
}