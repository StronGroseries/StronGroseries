package com.groseries.infrastructure.repository;

import com.groseries.domain.entity.GroceryList;
import com.groseries.domain.repository.GroceryListRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteGroceryListRepository implements GroceryListRepository {

    @Override
    public List<GroceryList> findAll() {
        String sql = "SELECT * FROM grocery_lists ORDER BY month DESC, name";
        List<GroceryList> lists = new ArrayList<>();
        try (var stmt = DatabaseConnection.getInstance().createStatement();
             var rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lists.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener listas", e);
        }
        return lists;
    }

    @Override
    public List<GroceryList> findByStoreId(Long storeId) {
        String sql = "SELECT * FROM grocery_lists WHERE store_id = ? ORDER BY month DESC";
        List<GroceryList> lists = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, storeId);
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lists.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener listas por tienda", e);
        }
        return lists;
    }

    @Override
    public Optional<GroceryList> findById(Long id) {
        String sql = "SELECT * FROM grocery_lists WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener lista por id", e);
        }
        return Optional.empty();
    }

    @Override
    public GroceryList save(GroceryList list) {
        if (list.getId() == null) {
            return insert(list);
        } else {
            return update(list);
        }
    }

    private GroceryList insert(GroceryList list) {
        String sql = "INSERT INTO grocery_lists (store_id, name, month, completed) VALUES (?, ?, ?, ?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, list.getStoreId());
            pstmt.setString(2, list.getName());
            pstmt.setString(3, list.getMonth().toString());
            pstmt.setInt(4, list.isCompleted() ? 1 : 0);
            pstmt.executeUpdate();
            try (var rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    list.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar lista", e);
        }
        return list;
    }

    private GroceryList update(GroceryList list) {
        String sql = "UPDATE grocery_lists SET store_id = ?, name = ?, month = ?, completed = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, list.getStoreId());
            pstmt.setString(2, list.getName());
            pstmt.setString(3, list.getMonth().toString());
            pstmt.setInt(4, list.isCompleted() ? 1 : 0);
            pstmt.setLong(5, list.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar lista", e);
        }
        return list;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM grocery_lists WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar lista", e);
        }
    }

    @Override
    public void deleteByMonth(YearMonth month) {
        String sql = "DELETE FROM grocery_lists WHERE month = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, month.toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar listas por mes", e);
        }
    }

    @Override
    public List<GroceryList> findCompletedByStoreId(Long storeId) {
        String sql = "SELECT * FROM grocery_lists WHERE store_id = ? AND completed = 1 ORDER BY month DESC";
        List<GroceryList> lists = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, storeId);
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lists.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener listas completadas por tienda", e);
        }
        return lists;
    }

    @Override
    public int countCompletedByStoreId(Long storeId) {
        String sql = "SELECT COUNT(*) FROM grocery_lists WHERE store_id = ? AND completed = 1";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, storeId);
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar listas completadas", e);
        }
        return 0;
    }

    @Override
    public List<GroceryList> findByDateRange(YearMonth start, YearMonth end) {
        String sql = "SELECT * FROM grocery_lists WHERE month >= ? AND month <= ? ORDER BY month DESC";
        List<GroceryList> lists = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, start.toString());
            pstmt.setString(2, end.toString());
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lists.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener listas por rango de fechas", e);
        }
        return lists;
    }

    @Override
    public List<GroceryList> findByItemNameContains(String itemName) {
        String sql = "SELECT DISTINCT gl.* FROM grocery_lists gl " +
                    "JOIN grocery_items gi ON gl.id = gi.grocery_list_id " +
                    "WHERE LOWER(gi.product_name) LIKE LOWER(?) ORDER BY gl.month DESC";
        List<GroceryList> lists = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, "%" + itemName + "%");
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lists.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar listas por item", e);
        }
        return lists;
    }

    private GroceryList mapResultSetToEntity(ResultSet rs) throws SQLException {
        GroceryList list = new GroceryList();
        list.setId(rs.getLong("id"));
        list.setStoreId(rs.getLong("store_id"));
        list.setName(rs.getString("name"));
        list.setMonth(YearMonth.parse(rs.getString("month")));
        list.setCompleted(rs.getInt("completed") == 1);
        return list;
    }
}