package com.groseries.infrastructure.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:groseries.db";
    private static Connection connection;

    public static Connection getInstance() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(DB_URL);
            } catch (SQLException e) {
                throw new RuntimeException("Error al conectar con SQLite", e);
            }
        }
        return connection;
    }

    public static void initializeSchema() {
        String createStores = "CREATE TABLE IF NOT EXISTS stores (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL," +
            "color TEXT," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "updated_at TEXT DEFAULT CURRENT_TIMESTAMP)";

        String createProducts = "CREATE TABLE IF NOT EXISTS products (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "store_id INTEGER NOT NULL," +
            "name TEXT NOT NULL," +
            "barcode TEXT," +
            "unit TEXT NOT NULL," +
            "product_type TEXT NOT NULL," +
            "category TEXT," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "updated_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE)";

        String createProductPrices = "CREATE TABLE IF NOT EXISTS product_prices (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "product_id INTEGER NOT NULL," +
            "price REAL NOT NULL," +
            "effective_date TEXT NOT NULL," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "updated_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE)";

        String createGroceryLists = "CREATE TABLE IF NOT EXISTS grocery_lists (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "store_id INTEGER NOT NULL," +
            "name TEXT NOT NULL," +
            "month TEXT NOT NULL," +
            "completed INTEGER DEFAULT 0," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "updated_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE)";

        String createGroceryItems = "CREATE TABLE IF NOT EXISTS grocery_items (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "grocery_list_id INTEGER NOT NULL," +
            "product_id INTEGER NOT NULL," +
            "product_name TEXT," +
            "unit TEXT," +
            "quantity INTEGER DEFAULT 1," +
            "price_at_purchase REAL," +
            "checked INTEGER DEFAULT 0," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "updated_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "FOREIGN KEY (grocery_list_id) REFERENCES grocery_lists(id) ON DELETE CASCADE," +
            "FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE)";

        String createUnits = "CREATE TABLE IF NOT EXISTS units (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL UNIQUE," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP)";

        String createProductTypes = "CREATE TABLE IF NOT EXISTS product_types (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL UNIQUE," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP)";

        String createCategories = "CREATE TABLE IF NOT EXISTS categories (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL UNIQUE," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP)";

        String createBudgets = "CREATE TABLE IF NOT EXISTS budgets (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "period TEXT NOT NULL UNIQUE," +
            "estimated_budget TEXT DEFAULT '0'," +
            "actual_spent TEXT DEFAULT '0'," +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
            "updated_at TEXT DEFAULT CURRENT_TIMESTAMP)";

        try (var stmt = getInstance().createStatement()) {
            stmt.execute(createStores);
            stmt.execute(createProducts);
            stmt.execute(createProductPrices);
            stmt.execute(createGroceryLists);
            stmt.execute(createGroceryItems);
            try { stmt.execute("ALTER TABLE grocery_items ADD COLUMN product_name TEXT"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE grocery_items ADD COLUMN unit TEXT"); } catch (SQLException ignored) {}
            stmt.execute(createUnits);
            stmt.execute(createProductTypes);
            stmt.execute(createCategories);
            stmt.execute(createBudgets);

            insertDefaultData(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Error al inicializar el esquema", e);
        }
    }

    private static void insertDefaultData(java.sql.Statement stmt) throws SQLException {
        //unidade
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Pieza')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Par')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Docena')");

        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Paquete')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Caja')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Blister')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Bolsa')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Costal')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Saco')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Bulto')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Tarima')");

        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Botella')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Lata')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Frasco')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Tubo')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Sobre')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Carton')");

        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Kilogramo')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Gramo')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Libra')");

        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Litro')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Galon')");

        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Metro')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Centimetro')");
        stmt.execute("INSERT OR IGNORE INTO units (name) VALUES ('Rollo')");

        // Tipos de compra
        stmt.execute("INSERT OR IGNORE INTO product_types (name) VALUES ('Recurrente')");
        stmt.execute("INSERT OR IGNORE INTO product_types (name) VALUES ('Eventual')");
        stmt.execute("INSERT OR IGNORE INTO product_types (name) VALUES ('Estacional')");
        stmt.execute("INSERT OR IGNORE INTO product_types (name) VALUES ('Imprevisto')");
        stmt.execute("INSERT OR IGNORE INTO product_types (name) VALUES ('Inusual')");

        //Categorias Supermercado
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Abarrotes')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Lacteos')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Panaderia')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Carnes')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Pescados y Mariscos')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Frutas')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Verduras')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Congelados')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Refrigerados')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Botanas')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Dulces')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Cereales')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Pastas y Arroces')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Enlatados')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Condimentos y Salsas')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Aceites y Grasas')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Bebidas')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Cafe y Te')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Alcohol')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Limpieza')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Cuidado Personal')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Higiene')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Bebe')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Mascotas')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Farmacia')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Hogar')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Desechables')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Papeleria')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Ropa')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Electronica')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Temporada')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Organic os')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Importados')");
        stmt.execute("INSERT OR IGNORE INTO categories (name) VALUES ('Mascotas')");
    }

    public static void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {}
            connection = null;
        }
    }
}