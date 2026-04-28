package com.groseries.infrastructure.repository;

import com.groseries.domain.entity.Budget;
import com.groseries.domain.repository.BudgetRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteBudgetRepository implements BudgetRepository {

    @Override
    public List<Budget> findAll() {
        String sql = "SELECT * FROM budgets ORDER BY period";
        List<Budget> budgets = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener budgets", e);
        }
        return budgets;
    }

    @Override
    public Optional<Budget> findByPeriod(YearMonth period) {
        String sql = "SELECT * FROM budgets WHERE period = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, period.toString());
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener budget por periodo", e);
        }
        return Optional.empty();
    }

    @Override
    public Budget save(Budget budget) {
        if (budget.getId() == null) {
            return insert(budget);
        } else {
            return update(budget);
        }
    }

    private Budget insert(Budget budget) {
        String sql = "INSERT INTO budgets (period, estimated_budget, actual_spent) VALUES (?, ?, ?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, budget.getPeriod().toString());
            pstmt.setString(2, budget.getEstimatedBudget() != null ? budget.getEstimatedBudget().toString() : "0");
            pstmt.setString(3, budget.getActualSpent() != null ? budget.getActualSpent().toString() : "0");
            pstmt.executeUpdate();
            try (var rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    budget.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar budget", e);
        }
        return budget;
    }

    private Budget update(Budget budget) {
        String sql = "UPDATE budgets SET estimated_budget = ?, actual_spent = ? WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, budget.getEstimatedBudget() != null ? budget.getEstimatedBudget().toString() : "0");
            pstmt.setString(2, budget.getActualSpent() != null ? budget.getActualSpent().toString() : "0");
            pstmt.setLong(3, budget.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar budget", e);
        }
        return budget;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM budgets WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar budget", e);
        }
    }

    private Budget mapResultSetToEntity(ResultSet rs) throws SQLException {
        Budget budget = new Budget();
        budget.setId(rs.getLong("id"));
        budget.setPeriod(YearMonth.parse(rs.getString("period")));
        budget.setEstimatedBudget(new BigDecimal(rs.getString("estimated_budget")));
        budget.setActualSpent(new BigDecimal(rs.getString("actual_spent")));
        return budget;
    }
}