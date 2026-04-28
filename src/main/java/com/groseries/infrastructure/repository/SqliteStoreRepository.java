package com.groseries.infrastructure.repository;

import com.groseries.domain.entity.Store;
import com.groseries.domain.repository.StoreRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteStoreRepository implements StoreRepository {

    @Override
    public List<Store> findAll() {
        String sql = "SELECT * FROM stores ORDER BY name";
        List<Store> stores = new ArrayList<>();
        try (var stmt = DatabaseConnection.getInstance().createStatement();
             var rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stores.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener tiendas", e);
        }
        return stores;
    }

    @Override
    public Optional<Store> findById(Long id) {
        String sql = "SELECT * FROM stores WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener tienda por id", e);
        }
        return Optional.empty();
    }

    @Override
    public Store save(Store store) {
        if (store.getId() == null) {
            return insert(store);
        } else {
            return update(store);
        }
    }

    private Store insert(Store store) {
        String sql = "INSERT INTO stores (name, color) VALUES (?, ?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, store.getName());
            pstmt.setString(2, store.getColor());
            pstmt.executeUpdate();
            try (var rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    store.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar tienda", e);
        }
        return store;
    }

    private Store update(Store store) {
        String sql = "UPDATE stores SET name = ?, color = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, store.getName());
            pstmt.setString(2, store.getColor());
            pstmt.setLong(3, store.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar tienda", e);
        }
        return store;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM stores WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar tienda", e);
        }
    }

    private Store mapResultSetToEntity(ResultSet rs) throws SQLException {
        Store store = new Store();
        store.setId(rs.getLong("id"));
        store.setName(rs.getString("name"));
        store.setColor(rs.getString("color"));
        return store;
    }
}