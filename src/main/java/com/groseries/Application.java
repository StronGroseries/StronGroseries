package com.groseries;

import com.groseries.application.service.*;
import com.groseries.domain.repository.*;
import com.groseries.infrastructure.ai.LocalAIService;
import com.groseries.infrastructure.database.DatabaseConnection;
import com.groseries.infrastructure.repository.*;
import com.groseries.presentation.controller.*;
import com.groseries.presentation.ui.MainFrame;

import javax.swing.*;

public class Application {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        DatabaseConnection.initializeSchema();
        LocalAIService.getInstance().initialize();

        StoreRepository storeRepository = new SqliteStoreRepository();
        ProductRepository productRepository = new SqliteProductRepository();
        ProductPriceRepository priceRepository = new SqliteProductPriceRepository();
        GroceryListRepository listRepository = new SqliteGroceryListRepository();
        GroceryItemRepository itemRepository = new SqliteGroceryItemRepository();
        UnitRepository unitRepository = new SqliteUnitRepository();
        ProductTypeRepository productTypeRepository = new SqliteProductTypeRepository();
        CategoryRepository categoryRepository = new SqliteCategoryRepository();
        BudgetRepository budgetRepository = new SqliteBudgetRepository();

        StoreService storeService = new StoreService(storeRepository);
        ProductService productService = new ProductService(productRepository, priceRepository, storeRepository);
        GroceryListService groceryListService = new GroceryListService(listRepository, itemRepository, productRepository, priceRepository, storeRepository);
        MasterListService masterListService = new MasterListService(listRepository, itemRepository);
        ConfigurationService configurationService = new ConfigurationService(unitRepository, productTypeRepository, categoryRepository);
        BudgetService budgetService = new BudgetService(listRepository, itemRepository, budgetRepository);

        StoreController storeController = new StoreController(storeService);
        ProductController productController = new ProductController(productService);
        GroceryListController groceryListController = new GroceryListController(groceryListService);
        MasterListController masterListController = new MasterListController(masterListService);
        ConfigurationController configurationController = new ConfigurationController(configurationService);
        BudgetController budgetController = new BudgetController(budgetService);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(storeController, productController, groceryListController,
                masterListController, configurationController, budgetController);
            frame.setVisible(true);
        });
    }
}