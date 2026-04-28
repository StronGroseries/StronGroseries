package com.groseries.infrastructure.repository;

import com.groseries.domain.entity.ProductPrice;
import com.groseries.domain.repository.ProductPriceRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteProductPriceRepository implements ProductPriceRepository {

    @Override
    public List<ProductPrice> findByProductId(Long productId) {
        String sql = "SELECT * FROM product_prices WHERE product_id = ? ORDER BY effective_date DESC";
        List<ProductPrice> prices = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, productId);
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    prices.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener precios", e);
        }
        return prices;
    }

    @Override
    public Optional<ProductPrice> findCurrentByProductId(Long productId) {
        String sql = "SELECT * FROM product_prices WHERE product_id = ? ORDER BY effective_date DESC, id DESC LIMIT 1";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, productId);
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener precio actual", e);
        }
        return Optional.empty();
    }

    @Override
    public ProductPrice save(ProductPrice price) {
        if (price.getId() == null) {
            return insert(price);
        } else {
            return update(price);
        }
    }

    private ProductPrice insert(ProductPrice price) {
        String sql = "INSERT INTO product_prices (product_id, price, effective_date) VALUES (?, ?, ?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, price.getProductId());
            pstmt.setDouble(2, price.getPrice().doubleValue());
            pstmt.setString(3, price.getEffectiveDate().toString());
            pstmt.executeUpdate();
            try (var rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    price.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar precio", e);
        }
        return price;
    }

    private ProductPrice update(ProductPrice price) {
        String sql = "UPDATE product_prices SET price = ?, effective_date = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setDouble(1, price.getPrice().doubleValue());
            pstmt.setString(2, price.getEffectiveDate().toString());
            pstmt.setLong(3, price.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar precio", e);
        }
        return price;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM product_prices WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar precio", e);
        }
    }

    private ProductPrice mapResultSetToEntity(ResultSet rs) throws SQLException {
        ProductPrice price = new ProductPrice();
        price.setId(rs.getLong("id"));
        price.setProductId(rs.getLong("product_id"));
        price.setPrice(java.math.BigDecimal.valueOf(rs.getDouble("price")));
        price.setEffectiveDate(LocalDate.parse(rs.getString("effective_date")));
        return price;
    }
}