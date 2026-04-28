package com.groseries.infrastructure.repository;

import com.groseries.domain.repository.CategoryRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteCategoryRepository implements CategoryRepository {

    @Override
    public List<String> findAll() {
        String sql = "SELECT name FROM categories ORDER BY name";
        List<String> categories = new ArrayList<>();
        try (var stmt = DatabaseConnection.getInstance().createStatement();
             var rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                categories.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener categorias", e);
        }
        return categories;
    }

    @Override
    public void save(String name) {
        String sql = "INSERT OR IGNORE INTO categories (name) VALUES (?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar categoria", e);
        }
    }

    @Override
    public void delete(String name) {
        String sql = "DELETE FROM categories WHERE name = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar categoria", e);
        }
    }
}