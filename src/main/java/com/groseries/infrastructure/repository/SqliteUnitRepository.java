package com.groseries.infrastructure.repository;

import com.groseries.domain.repository.UnitRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteUnitRepository implements UnitRepository {

    @Override
    public List<String> findAll() {
        String sql = "SELECT name FROM units ORDER BY name";
        List<String> units = new ArrayList<>();
        try (var stmt = DatabaseConnection.getInstance().createStatement();
             var rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                units.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener unidades", e);
        }
        return units;
    }

    @Override
    public void save(String name) {
        String sql = "INSERT OR IGNORE INTO units (name) VALUES (?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar unidad", e);
        }
    }

    @Override
    public void delete(String name) {
        String sql = "DELETE FROM units WHERE name = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar unidad", e);
        }
    }
}