package com.groseries.infrastructure.repository;

import com.groseries.domain.entity.Product;
import com.groseries.domain.repository.ProductRepository;
import com.groseries.infrastructure.database.DatabaseConnection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteProductRepository implements ProductRepository {

    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY name";
        List<Product> products = new ArrayList<>();
        try (var stmt = DatabaseConnection.getInstance().createStatement();
             var rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener productos", e);
        }
        return products;
    }

    @Override
    public List<Product> findByStoreId(Long storeId) {
        String sql = "SELECT * FROM products WHERE store_id = ? ORDER BY name";
        List<Product> products = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, storeId);
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener productos por tienda", e);
        }
        return products;
    }

    @Override
    public List<Product> findRecurrentByStoreId(Long storeId) {
        String sql = "SELECT * FROM products WHERE store_id = ? AND product_type = 'Recurrente' ORDER BY name";
        List<Product> products = new ArrayList<>();
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, storeId);
            try (var rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener productos recurrentes por tienda", e);
        }
        return products;
    }

    @Override
    public Optional<Product> findById(Long id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener producto por id", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Product> findByBarcode(String barcode) {
        String sql = "SELECT * FROM products WHERE barcode = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, barcode);
            try (var rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener producto por barcode", e);
        }
        return Optional.empty();
    }

    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            return insert(product);
        } else {
            return update(product);
        }
    }

    private Product insert(Product product) {
        String sql = "INSERT INTO products (store_id, name, barcode, unit, product_type, category) VALUES (?, ?, ?, ?, ?, ?)";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, product.getStoreId());
            pstmt.setString(2, product.getName());
            pstmt.setString(3, product.getBarcode());
            pstmt.setString(4, product.getUnit());
            pstmt.setString(5, product.getProductType());
            pstmt.setString(6, product.getCategory());
            pstmt.executeUpdate();
            try (var rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar producto", e);
        }
        return product;
    }

    private Product update(Product product) {
        String sql = "UPDATE products SET store_id = ?, name = ?, barcode = ?, unit = ?, product_type = ?, category = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, product.getStoreId());
            pstmt.setString(2, product.getName());
            pstmt.setString(3, product.getBarcode());
            pstmt.setString(4, product.getUnit());
            pstmt.setString(5, product.getProductType());
            pstmt.setString(6, product.getCategory());
            pstmt.setLong(7, product.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar producto", e);
        }
        return product;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (var pstmt = DatabaseConnection.getInstance().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar producto", e);
        }
    }

    private Product mapResultSetToEntity(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setStoreId(rs.getLong("store_id"));
        product.setName(rs.getString("name"));
        product.setBarcode(rs.getString("barcode"));
        product.setUnit(rs.getString("unit"));
        product.setProductType(rs.getString("product_type"));
        product.setCategory(rs.getString("category"));
        return product;
    }
}