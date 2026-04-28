package com.groseries.infrastructure.repository;

import com.groseries.domain.repository.ProductTypeRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteProductTypeRepository implements ProductTypeRepository {

    @Override
    public List<String> findAll() {
        String sql = "SELECT name FROM product_types ORDER BY name";
        List<String> types = new ArrayList<>();
        try (var stmt = DatabaseConnection.getInstance().createStatement();
             var rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                types.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener tipos de producto", e);
        }
        return types;
    }

    @Override
    public void save(String name) {
        String sql = "INSERT OR IGNORE INTO product_types (name) VALUES (?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar tipo de producto", e);
        }
    }

    @Override
    public void delete(String name) {
        String sql = "DELETE FROM product_types WHERE name = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar tipo de producto", e);
        }
    }
}