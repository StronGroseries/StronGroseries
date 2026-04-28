package com.groseries.presentation.ui;

import com.groseries.application.dto.*;
import com.groseries.application.service.PdfExportService;
import com.groseries.application.service.ExcelExportService;
import com.groseries.infrastructure.ai.LocalAIService;
import com.groseries.infrastructure.database.DatabaseConnection;
import com.groseries.presentation.controller.*;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import net.miginfocom.swing.MigLayout;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

public class MainFrame extends JFrame {
    private final StoreController storeController;
    private final ProductController productController;
    private final GroceryListController groceryListController;
    private final MasterListController masterListController;
    private final ConfigurationController configurationController;
    private final BudgetController budgetController;
    private final PdfExportService pdfExportService;
    private final ExcelExportService excelExportService;
    private final com.groseries.application.util.UndoRedoStack<com.groseries.application.util.ItemOperation> undoStack =
        new com.groseries.application.util.UndoRedoStack<>(50);

    private JTabbedPane tabbedPane;
    private JTable storesTable;
    private JTable productsTable;
    private JTable listsTable;
    private JTable masterTable;
    private JTable budgetTable;
    private JButton reconcileBtn = null;
    private JButton chartBtn = null;
    private JTable itemsTable;
    private javax.swing.table.DefaultTableModel itemsTableModel;
    private java.util.List<Long> itemsIds = new java.util.ArrayList<>();
    private java.util.List<Long> listIds = new java.util.ArrayList<>();
    private Long selectedStoreId;
    private Long selectedProductId;
    private Long selectedListId;
    private JTextField searchField;
    private JComboBox<String> storeFilterCombo;
    private JTable recommendationsTable;
    private JTable forecastTable;
    private JTable anomaliesTable;
    private JTable searchResultsTable;
    private javax.swing.table.DefaultTableModel recommendationsModel;
    private javax.swing.table.DefaultTableModel forecastModel;
    private javax.swing.table.DefaultTableModel anomaliesModel;
    private javax.swing.table.DefaultTableModel searchResultsModel;
    private javax.swing.table.DefaultTableModel dashboardRecommendationsModel;
    private javax.swing.table.DefaultTableModel dashboardSummaryModel;
    private JTable dashboardSummaryTable;
    private org.jfree.chart.ChartPanel dashboardChartPanel;
    private JTextField semanticSearchField;

    public MainFrame(StoreController storeController, ProductController productController,
                     GroceryListController groceryListController, MasterListController masterListController,
                     ConfigurationController configurationController, BudgetController budgetController) {
        this.storeController = storeController;
        this.productController = productController;
        this.groceryListController = groceryListController;
        this.masterListController = masterListController;
        this.configurationController = configurationController;
        this.budgetController = budgetController;
        this.pdfExportService = new PdfExportService();
        this.excelExportService = new ExcelExportService();

        setupUI();
        loadAllData();
    }

    private void setupUI() {
        setTitle("\uD83D\uDED2 StrongGroseries - Gestión de Compras");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        try {
            java.awt.Image iconImage = null;
            java.net.URL iconUrl = getClass().getClassLoader().getResource("icon.png");
            if (iconUrl != null) {
                iconImage = new javax.swing.ImageIcon(iconUrl).getImage();
            } else {
                java.awt.image.BufferedImage buf = javax.imageio.ImageIO.read(new java.io.File("icon.png"));
                iconImage = buf;
            }

            setIconImage(iconImage);

            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("mac")) {
                try {
                    Class<?> appClass = Class.forName("com.apple.eawt.Application");
                    Object app = appClass.getMethod("getApplication").invoke(null);
                    Method setDockIconMethod = appClass.getMethod("setDockIconImage", java.awt.Image.class);
                    setDockIconMethod.invoke(app, iconImage);
                    Method setDockNameMethod = appClass.getMethod("setDockIconName", String.class);
                    setDockNameMethod.invoke(app, "StronGroseries");
                } catch (Exception e) {
                }
            } else if (java.awt.Taskbar.isTaskbarSupported()) {
                java.awt.Taskbar.getTaskbar().setIconImage(iconImage);
            }
        } catch (Exception e) {
            System.err.println("No se pudo cargar el icono: " + e.getMessage());
        }

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Dashboard", createIcon(FontAwesomeSolid.HOME), createDashboardPanel());
        tabbedPane.addTab("Tiendas", createIcon(FontAwesomeSolid.STORE), createStoresPanel());
        tabbedPane.addTab("Productos", createIcon(FontAwesomeSolid.SHOPPING_BAG), createProductsPanel());
        tabbedPane.addTab("Listas", createIcon(FontAwesomeSolid.SHOPPING_CART), createListsPanel());
        tabbedPane.addTab("Lista Maestra", createIcon(FontAwesomeSolid.LIST_ALT), createMasterListPanel());
        tabbedPane.addTab("Presupuesto", createIcon(FontAwesomeSolid.CHART_PIE), createBudgetPanel());
        tabbedPane.addTab("Configuración", createIcon(FontAwesomeSolid.COG), createConfigurationPanel());
        tabbedPane.addTab("IA Local", createIcon(FontAwesomeSolid.BRAIN), createAIPanel());

        add(tabbedPane);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel quickActionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        quickActionsPanel.setBorder(BorderFactory.createTitledBorder("Operaciones Rápidas"));
        quickActionsPanel.add(createIconButton("Nueva Lista", FontAwesomeSolid.PLUS, e -> showListDialog(null)));
        quickActionsPanel.add(createIconButton("Agregar Producto", FontAwesomeSolid.PLUS, e -> showProductDialog(null)));
        quickActionsPanel.add(createIconButton("Actualizar", FontAwesomeSolid.SYNC, e -> {
            loadDashboardSummary();
            loadDashboardChart();
        }));
        panel.add(quickActionsPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        String[] summaryColumns = {"Mes", "Presupuestado", "Gasto Real", "Diferencia"};
        dashboardSummaryModel = new javax.swing.table.DefaultTableModel(new Object[0][4], summaryColumns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        dashboardSummaryTable = new JTable(dashboardSummaryModel);
        dashboardSummaryTable.setRowHeight(22);
        dashboardSummaryTable.getColumn("Diferencia").setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                String text = value != null ? value.toString() : "";
                setText(text);
                if (text.contains("sobregasto")) {
                    setForeground(java.awt.Color.RED);
                } else if (!text.startsWith("-")) {
                    setForeground(new java.awt.Color(46, 125, 50));
                } else {
                    setForeground(java.awt.Color.BLACK);
                }
                return this;
            }
        });

        JPanel summaryContainer = new JPanel(new BorderLayout());
        summaryContainer.setBorder(BorderFactory.createTitledBorder("Resumen " + Year.now().getValue()));
        summaryContainer.add(new JScrollPane(dashboardSummaryTable), BorderLayout.CENTER);

        org.jfree.data.category.DefaultCategoryDataset dataset = new org.jfree.data.category.DefaultCategoryDataset();
        dashboardChartPanel = new org.jfree.chart.ChartPanel(null);
        dashboardChartPanel.setPreferredSize(new Dimension(400, 300));

        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBorder(BorderFactory.createTitledBorder("Gráfica de Presupuesto"));
        chartContainer.add(dashboardChartPanel, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, summaryContainer, chartContainer);
        splitPane.setResizeWeight(0.5);
        splitPane.setDividerLocation(0.5);
        centerPanel.add(splitPane, BorderLayout.CENTER);

        panel.add(centerPanel, BorderLayout.CENTER);

        String[] recColumns = {"Producto", "Categoría", "Confianza", "Tipo", "Razón"};
        dashboardRecommendationsModel = new javax.swing.table.DefaultTableModel(new Object[0][5], recColumns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable recTable = new JTable(dashboardRecommendationsModel);
        recTable.setRowHeight(25);
        recTable.getColumn("Confianza").setPreferredWidth(60);
        recTable.getColumn("Tipo").setPreferredWidth(80);

        JPanel recPanel = new JPanel(new BorderLayout());
        recPanel.setBorder(BorderFactory.createTitledBorder("Recomendaciones IA"));

        JPanel recBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshRecBtn = createIconButton("Actualizar", FontAwesomeSolid.SYNC, e -> loadDashboardRecommendations());
        JButton addToListBtn = createIconButton("Agregar a Lista", FontAwesomeSolid.PLUS, e -> addSelectedRecommendationToList(recTable));
        recBtnPanel.add(refreshRecBtn);
        recBtnPanel.add(addToListBtn);
        recPanel.add(recBtnPanel, BorderLayout.NORTH);

        JScrollPane recScroll = new JScrollPane(recTable);
        recScroll.setPreferredSize(new Dimension(0, 150));
        recPanel.add(recScroll, BorderLayout.CENTER);

        panel.add(recPanel, BorderLayout.SOUTH);

        loadDashboardSummary();
        loadDashboardChart();
        loadDashboardRecommendations();

        return panel;
    }

    private void loadDashboardSummary() {
        int currentYear = Year.now().getValue();
        List<BudgetDto> budgets = budgetController.getMonthlyBudgets(currentYear);

        BigDecimal totalEstimated = BigDecimal.ZERO;
        BigDecimal totalActual = BigDecimal.ZERO;
        dashboardSummaryModel.setRowCount(0);

        for (BudgetDto b : budgets) {
            double estimated = b.estimatedBudget() != null ? b.estimatedBudget().doubleValue() : 0;
            double actual = b.actualSpent() != null ? b.actualSpent().doubleValue() : 0;
            double diff = estimated - actual;
            totalEstimated = totalEstimated.add(b.estimatedBudget() != null ? b.estimatedBudget() : BigDecimal.ZERO);
            totalActual = totalActual.add(b.actualSpent() != null ? b.actualSpent() : BigDecimal.ZERO);
            String diffStr = diff >= 0 ? String.format("$%.2f", diff) : String.format("-$%.2f", Math.abs(diff));
            String diffStyle = diff < 0 ? " (sobregasto)" : "";
            dashboardSummaryModel.addRow(new Object[]{b.period(), String.format("$%.2f", estimated), String.format("$%.2f", actual), diffStr + diffStyle});
        }

        BigDecimal totalDiff = totalEstimated.subtract(totalActual);
        dashboardSummaryModel.addRow(new Object[]{"TOTAL", String.format("$%.2f", totalEstimated), String.format("$%.2f", totalActual),
            (totalDiff.compareTo(BigDecimal.ZERO) >= 0 ? "$" : "-$") + String.format("%.2f", totalDiff.abs())});
    }

    private void loadDashboardChart() {
        int currentYear = Year.now().getValue();
        List<BudgetDto> budgets = budgetController.getMonthlyBudgets(currentYear);

        org.jfree.data.category.DefaultCategoryDataset dataset = new org.jfree.data.category.DefaultCategoryDataset();
        for (BudgetDto b : budgets) {
            double estimated = b.estimatedBudget() != null ? b.estimatedBudget().doubleValue() : 0;
            double actual = b.actualSpent() != null ? b.actualSpent().doubleValue() : 0;
            dataset.addValue(estimated, "Presupuesto", b.period());
            dataset.addValue(actual, "Real", b.period());
            dataset.addValue(estimated - actual, "Diferencia", b.period());
        }

        org.jfree.chart.JFreeChart chart = org.jfree.chart.ChartFactory.createBarChart(
            "Presupuesto Anual " + currentYear, "", "$", dataset,
            org.jfree.chart.plot.PlotOrientation.VERTICAL, true, true, false);
        chart.getCategoryPlot().getDomainAxis().setCategoryMargin(0.15);
        dashboardChartPanel.setChart(chart);
    }

    private void loadDashboardRecommendations() {
        try {
            List<com.groseries.core.model.ProductSuggestion> recommendations =
                LocalAIService.getInstance().recommend(com.groseries.core.model.UserContext.builder().build());

            dashboardRecommendationsModel.setRowCount(0);
            if (recommendations.isEmpty()) {
                dashboardRecommendationsModel.addRow(new Object[]{"Sin datos", "", "0%", "", "No hay suficientes datos de compra"});
            } else {
                for (com.groseries.core.model.ProductSuggestion suggestion : recommendations) {
                    dashboardRecommendationsModel.addRow(new Object[]{
                        suggestion.productName(),
                        suggestion.category(),
                        String.format("%.0f%%", suggestion.confidence() * 100),
                        suggestion.type() != null ? suggestion.type().name() : "",
                        suggestion.reason()
                    });
                }
            }
        } catch (Exception e) {
            dashboardRecommendationsModel.setRowCount(0);
            dashboardRecommendationsModel.addRow(new Object[]{"Error", "", "0%", "", e.getMessage()});
        }
    }

    private void addSelectedRecommendationToList(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showMessageDialogWithIcon("Aviso", "Seleccione un producto de la lista");
            return;
        }
        String productName = (String) table.getValueAt(row, 0);
        String category = (String) table.getValueAt(row, 1);

        List<GroceryListDto> lists = groceryListController.getAllLists().stream()
            .filter(l -> !l.completed())
            .collect(Collectors.toList());

        if (lists.isEmpty()) {
            showMessageDialogWithIcon("Aviso", "No hay listas activas. Cree una nueva lista primero.");
            return;
        }

        JComboBox<GroceryListDto> listCombo = new JComboBox<>(lists.toArray(new GroceryListDto[0]));
        JPanel p = new JPanel(new GridLayout(2, 1, 5, 5));
        p.add(new JLabel("Seleccione lista:"));
        p.add(listCombo);

        int result = showConfirmDialogWithIcons("Agregar a Lista", p);
        if (result == JOptionPane.OK_OPTION) {
            GroceryListDto selectedList = (GroceryListDto) listCombo.getSelectedItem();
            List<ProductDto> products = productController.getAllProducts();
            ProductDto product = products.stream()
                .filter(pr -> pr.name().equalsIgnoreCase(productName))
                .findFirst()
                .orElse(null);

            if (product != null) {
                groceryListController.addItem(selectedList.id(), product.id(), 1);
                showMessageDialogWithIcon("Éxito", productName + " agregado a " + selectedList.name());
            } else {
                showMessageDialogWithIcon("Aviso", "Producto no encontrado: " + productName);
            }
        }
    }

    private JPanel createStoresPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Nombre", "Color"};
        storesTable = new JTable(new javax.swing.table.DefaultTableModel(new Object[0][2], columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        storesTable.getColumn("Color").setCellRenderer(new ColorRenderer());
        storesTable.setRowHeight(25);
        storesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = storesTable.getSelectedRow();
                if (row >= 0) {
                    String name = (String) storesTable.getModel().getValueAt(row, 0);
                    selectedStoreId = findStoreIdByName(name);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(storesTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(createIconButton("Nueva Tienda", FontAwesomeSolid.PLUS, e -> showStoreDialog(null)));
        btnPanel.add(createIconButton("Editar", FontAwesomeSolid.EDIT, e -> editSelectedStore()));
        btnPanel.add(createIconButton("Eliminar", FontAwesomeSolid.TRASH, e -> deleteSelectedStore()));
        btnPanel.add(createIconButton("Actualizar", FontAwesomeSolid.SYNC, e -> loadStores()));
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        searchField = new JTextField(20);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterProducts(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterProducts(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterProducts(); }
        });

        storeFilterCombo = new JComboBox<>(new String[]{"Todas"});
        storeFilterCombo.addActionListener(e -> filterProducts());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Buscar:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Tienda:"));
        searchPanel.add(storeFilterCombo);
        panel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"Tienda", "Nombre", "Unidad", "Tipo", "Categoria", "Precio", ""};
        productsTable = new JTable(new javax.swing.table.DefaultTableModel(new Object[0][7], columns) {
            @Override public boolean isCellEditable(int row, int col) { return col == 6; }
        });
        productsTable.setRowHeight(30);
        productsTable.getColumn("").setWidth(80);
        productsTable.getColumn("").setMaxWidth(80);
        productsTable.getColumn("").setCellRenderer(new ButtonRenderer());
        productsTable.getColumn("").setCellEditor(new ButtonEditor(productsTable));
        productsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = productsTable.getSelectedRow();
                if (row >= 0) {
                    String name = (String) productsTable.getModel().getValueAt(row, 1);
                    String store = (String) productsTable.getModel().getValueAt(row, 0);
                    selectedProductId = findProductIdByNameAndStore(name, store);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(productsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
btnPanel.add(createIconButton("Nuevo Producto", FontAwesomeSolid.PLUS, e -> showProductDialog(null)));
        btnPanel.add(createIconButton("Editar", FontAwesomeSolid.EDIT, e -> editSelectedProduct()));
        btnPanel.add(createIconButton("Gestionar Precios", FontAwesomeSolid.MONEY_BILL_ALT, e -> {
            if (selectedProductId != null) showPriceHistoryDialog(selectedProductId);
        }));
        btnPanel.add(createIconButton("Eliminar", FontAwesomeSolid.TRASH, e -> deleteSelectedProduct()));
        btnPanel.add(createIconButton("Actualizar", FontAwesomeSolid.SYNC, e -> loadProducts()));
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private Long findProductIdByNameAndStore(String name, String storeName) {
        return productController.getAllProducts().stream()
            .filter(p -> p.name().equals(name) && p.storeName().equals(storeName))
            .findFirst()
            .map(ProductDto::id)
            .orElse(null);
    }

    private List<ProductDto> allProducts = new ArrayList<>();

    private void filterProducts() {
        if (searchField == null) return;
        String query = searchField.getText().toLowerCase();
        String selectedStore = (String) storeFilterCombo.getSelectedItem();
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) productsTable.getModel();
        model.setRowCount(0);
        for (ProductDto p : allProducts) {
            boolean matchesStore = selectedStore == null || selectedStore.equals("Todas") || p.storeName().equals(selectedStore);
            boolean matchesQuery = query.isEmpty() ||
                p.name().toLowerCase().contains(query) ||
                p.category().toLowerCase().contains(query);
            if (matchesStore && matchesQuery) {
                model.addRow(new Object[]{
                    p.storeName(), p.name(),
                    p.unit(), p.productType(), p.category(),
                    p.currentPrice() != null ? String.format("$%.2f", p.currentPrice()) : "$0.00"
                });
            }
        }
    }

    private JPanel createListsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);

        JPanel leftPanel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField listSearchField = new JTextField(15);
        JButton searchItemsBtn = new JButton("Buscar Items");
        searchItemsBtn.addActionListener(e -> {
            String query = listSearchField.getText().trim();
            if (!query.isEmpty()) {
                List<GroceryListDto> results = groceryListController.searchListsByItemName(query);
                loadSearchResults(results);
            }
        });
        JButton clearSearchBtn = new JButton("Limpiar");
        clearSearchBtn.addActionListener(e -> {
            listSearchField.setText("");
            loadLists();
        });
        searchPanel.add(new JLabel("Buscar:"));
        searchPanel.add(listSearchField);
        searchPanel.add(searchItemsBtn);
        searchPanel.add(clearSearchBtn);
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"Tienda", "Nombre", "Mes", "Items", "Total Est."};
        listsTable = new JTable(new javax.swing.table.DefaultTableModel(new Object[0][5], columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        listsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = listsTable.getSelectedRow();
                if (row >= 0) {
                    selectedListId = getListIdAtRow(row);
                    loadItems();
                }
            }
        });
        leftPanel.add(new JScrollPane(listsTable), BorderLayout.CENTER);

        JLabel streakLabel = new JLabel("");
        streakLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        leftPanel.add(streakLabel, BorderLayout.NORTH);

        listsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = listsTable.getSelectedRow();
                if (row >= 0) {
                    selectedListId = getListIdAtRow(row);
                    loadItems();
                    updateStreakLabel(streakLabel);
                }
            }
        });

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftBtns.add(createIconButton("Nueva Lista", FontAwesomeSolid.PLUS, e -> showListDialog(null)));
        leftBtns.add(createIconButton("Editar", FontAwesomeSolid.EDIT, e -> editSelectedList()));
        leftBtns.add(createIconButton("Eliminar", FontAwesomeSolid.TRASH, e -> deleteSelectedList()));
        leftBtns.add(createIconButton("Actualizar", FontAwesomeSolid.SYNC, e -> loadLists()));
        leftPanel.add(leftBtns, BorderLayout.SOUTH);

        String[] itemColumns = {"Producto", "Cantidad", "Unidad", "Precio", "Total", "Editar", "Eliminar"};
        itemsTableModel = new javax.swing.table.DefaultTableModel(new Object[0][7], itemColumns) {
            @Override public boolean isCellEditable(int row, int col) { return col == 1 || col == 5 || col == 6; }
            @Override public void setValueAt(Object value, int row, int col) {
                if (col == 1) super.setValueAt(value, row, col);
            }
        };
        itemsTable = new JTable(itemsTableModel);
        itemsTable.setRowHeight(30);
        itemsTable.setFillsViewportHeight(true);
        itemsTable.getColumn("Producto").setPreferredWidth(150);
        itemsTable.getColumn("Cantidad").setWidth(70);
        itemsTable.getColumn("Cantidad").setMaxWidth(70);
        itemsTable.getColumn("Unidad").setWidth(80);
        itemsTable.getColumn("Unidad").setMaxWidth(80);
        itemsTable.getColumn("Precio").setWidth(80);
        itemsTable.getColumn("Precio").setMaxWidth(80);
        itemsTable.getColumn("Total").setWidth(80);
        itemsTable.getColumn("Total").setMaxWidth(80);
        itemsTable.getColumn("Editar").setWidth(70);
        itemsTable.getColumn("Editar").setMaxWidth(70);
        itemsTable.getColumn("Eliminar").setWidth(70);
        itemsTable.getColumn("Eliminar").setMaxWidth(70);
        itemsTable.getColumn("Editar").setCellRenderer(new javax.swing.table.TableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JButton btn = new JButton("Editar");
                btn.setOpaque(true);
                return btn;
            }
        });
        itemsTable.getColumn("Editar").setCellEditor(new EditItemEditor());
        itemsTable.getColumn("Eliminar").setCellRenderer(new javax.swing.table.TableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JButton btn = new JButton("Eliminar");
                btn.setOpaque(true);
                return btn;
            }
        });
        itemsTable.getColumn("Eliminar").setCellEditor(new DeleteItemEditor());

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Items"));
        rightPanel.add(new JScrollPane(itemsTable), BorderLayout.CENTER);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rightBtns.add(createIconButton("Agregar Item", FontAwesomeSolid.PLUS, e -> showAddItemDialog()));
        rightBtns.add(createIconButton("Deshacer", FontAwesomeSolid.UNDO, e -> performUndo()));
        rightBtns.add(createIconButton("Actualizar", FontAwesomeSolid.SYNC, e -> { loadItems(); loadLists(); }));
        rightPanel.add(rightBtns, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        splitPane.setResizeWeight(0.6);

        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private Long getItemIdAtRow(int row) {
        if (row < 0 || row >= itemsIds.size()) return null;
        return itemsIds.get(row);
    }

    private void showEditItemDialog(Long itemId) {
        List<GroceryItemDto> items = groceryListController.getItemsByListId(selectedListId);
        GroceryItemDto item = items.stream().filter(i -> i.id().equals(itemId)).findFirst().orElse(null);
        if (item == null) return;

        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(item.quantity(), 1, 999, 1));

        JPanel panel = new JPanel(new GridLayout(1, 2, 5, 5));
        panel.add(new JLabel("Cantidad:")); panel.add(quantitySpinner);

        int result = showConfirmDialogWithIcons("Editar Item", panel);
        if (result == JOptionPane.OK_OPTION) {
            int quantity = (Integer) quantitySpinner.getValue();
            com.groseries.application.util.ItemOperation op =
                com.groseries.application.util.ItemOperation.updateQuantity(itemId, selectedListId, item.quantity(), item.unit());
            undoStack.push(op);
            groceryListController.updateItemQuantity(itemId, quantity, item.unit());
            loadItems();
            loadLists();
        }
    }

    private JPanel createMasterListPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Mes", "Tiendas", "Total"};
        masterTable = new JTable(new javax.swing.table.DefaultTableModel(new Object[0][3], columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        masterTable.setRowHeight(25);
        masterTable.getColumn("Mes").setPreferredWidth(300);
        masterTable.getColumn("Tiendas").setWidth(100);
        masterTable.getColumn("Total").setMaxWidth(100);

        JScrollPane scrollPane = new JScrollPane(masterTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(createIconButton("Actualizar", FontAwesomeSolid.SYNC, e -> loadMasterList()));
        btnPanel.add(createIconButton("Ver Detalle", FontAwesomeSolid.EYE, e -> showMasterListDetail()));
        btnPanel.add(createIconButton("Exportar a PDF", FontAwesomeSolid.FILE_PDF, e -> exportMasterListToPdf()));
        btnPanel.add(createIconButton("Exportar a Excel", FontAwesomeSolid.FILE_EXCEL, e -> exportMasterListToExcel()));
        btnPanel.add(createIconButton("Eliminar", FontAwesomeSolid.TRASH, e -> deleteSelectedMasterList()));
        btnPanel.add(createIconButton("Sugerir RollOver", FontAwesomeSolid.CALCULATOR, e -> suggestRolloverFromMasterList()));
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBudgetPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Vista:"));
        JComboBox<String> viewModeCombo = new JComboBox<>(new String[]{"Mensual", "Anual"});
        topPanel.add(viewModeCombo);
        topPanel.add(new JLabel("Año:"));
        JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(java.time.Year.now().getValue(), 2020, 2100, 1));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(yearSpinner, "0");
        yearSpinner.setEditor(editor);
        topPanel.add(yearSpinner);
        topPanel.add(createButton("Cargar", e -> loadBudgetData(viewModeCombo.getSelectedItem().toString(), (Integer) yearSpinner.getValue())));
        JButton rolloverBtn = new JButton("Sugerir RollOver");
        rolloverBtn.addActionListener(e -> {
            int year = (Integer) yearSpinner.getValue();
            java.time.YearMonth current = java.time.YearMonth.now();
            BigDecimal suggested = budgetController.getSuggestedRollover(year, current.getMonthValue(), null);
            if (suggested.compareTo(BigDecimal.ZERO) > 0) {
                showMessageDialogWithIcon("RollOver Sugerido", String.format("Para el próximo mes se sugiere agregar: $%.2f", suggested));
            } else {
                showMessageDialogWithIcon("RollOver", "No hay rollover sugerido para este mes");
            }
        });
        topPanel.add(rolloverBtn);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Periodo", "Presupuesto Est.", "Gasto Real", "Diferencia", "Accion"};
        budgetTable = new JTable(new javax.swing.table.DefaultTableModel(new Object[0][5], columns) {
            @Override public boolean isCellEditable(int row, int col) { return col == 4; }
            @Override public Object getValueAt(int row, int col) { return col == 4 ? super.getValueAt(row, col) : super.getValueAt(row, col); }
            @Override public void setValueAt(Object value, int row, int col) { if (col != 4) super.setValueAt(value, row, col); }
        });
        budgetTable.setRowHeight(25);
        budgetTable.getColumn("Periodo").setPreferredWidth(120);
        budgetTable.getColumn("Presupuesto Est.").setPreferredWidth(100);
        budgetTable.getColumn("Gasto Real").setPreferredWidth(100);
        budgetTable.getColumn("Diferencia").setPreferredWidth(240);
        budgetTable.getColumn("Accion").setPreferredWidth(90);
        budgetTable.getColumn("Diferencia").setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                String text = value != null ? value.toString() : "";
                setText(text);
                if (text.contains("sobregasto")) {
                    setForeground(java.awt.Color.RED);
                } else if (!text.startsWith("-")) {
                    setForeground(new java.awt.Color(46, 125, 50));
                } else {
                    setForeground(java.awt.Color.WHITE);
                }
                return this;
            }
        });
        budgetTable.getColumn("Accion").setWidth(90);
        budgetTable.getColumn("Accion").setMaxWidth(90);
        budgetTable.getColumn("Accion").setCellRenderer(new javax.swing.table.TableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JButton btn = new JButton(value != null ? value.toString() : "Ver");
                btn.setOpaque(true);
                FontIcon icon = FontIcon.of(FontAwesomeSolid.EYE, 16);
                icon.setIconColor(java.awt.Color.WHITE);
                btn.setIcon(icon);
                return btn;
            }
        });

        class BudgetActionEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
            private JButton btn = new JButton("Ver");
            public BudgetActionEditor() {
                FontIcon icon = FontIcon.of(FontAwesomeSolid.EYE, 16);
                icon.setIconColor(java.awt.Color.WHITE);
                btn.setIcon(icon);
                btn.addActionListener(e -> {
                    int r = budgetTable.getSelectedRow();
                    if (r >= 0) {
                        javax.swing.table.DefaultTableModel m = (javax.swing.table.DefaultTableModel) budgetTable.getModel();
                        String action = (String) m.getValueAt(r, 4);
                        if ("Conciliar".equals(action)) {
                            showReconcileDialog();
                        } else {
                            showBudgetChart();
                        }
                    }
                    fireEditingStopped();
                });
            }
            @Override
            public java.awt.Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                btn.setText(value != null ? value.toString() : "Ver");
                return btn;
            }
            @Override
            public Object getCellEditorValue() { return btn.getText(); }
        }
        budgetTable.getColumn("Accion").setCellEditor(new BudgetActionEditor());

        JScrollPane scrollPane = new JScrollPane(budgetTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadBudgetData(String viewMode, int year) {
        List<BudgetDto> budgets;
        if ("Anual".equals(viewMode)) {
            budgets = budgetController.getYearlyBudgets();
        } else {
            budgets = budgetController.getMonthlyBudgets(year);
        }
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) budgetTable.getModel();
        model.setRowCount(0);
        java.time.YearMonth current = java.time.YearMonth.now();
        for (BudgetDto b : budgets) {
            if (!"Anual".equals(viewMode)) {
                java.time.YearMonth itemMonth = java.time.YearMonth.of(b.year(), b.month());
                if (itemMonth.isAfter(current.plusMonths(1))) continue;
            }
            String diffStr = b.difference() != null ? String.format("$%.2f", b.difference()) : "$0.00";
            String diffStyle = b.difference() != null && b.difference().doubleValue() < 0 ? " (sobregasto)" : "";
            String actionText = "Anual".equals(viewMode) ? "Ver Grafica" : "Conciliar";
            String actualStr = b.actualSpent() != null ? String.format("$%.2f", b.actualSpent()) : "-";
            model.addRow(new Object[]{
                b.period(),
                b.estimatedBudget() != null ? String.format("$%.2f", b.estimatedBudget()) : "$0.00",
                actualStr,
                diffStr + diffStyle,
                actionText
            });
        }
    }

    private void showReconcileDialog() {
        int row = budgetTable.getSelectedRow();
        if (row < 0) {
            showMessageDialogWithIcon("Error", "Seleccione un periodo");
            return;
        }
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) budgetTable.getModel();
        String period = (String) model.getValueAt(row, 0);
        int currentYear = java.time.Year.now().getValue();
        List<BudgetDto> allBudgets = budgetController.getMonthlyBudgets(currentYear);
        BudgetDto selectedBudget = allBudgets.stream()
            .filter(b -> b.period().equals(period))
            .findFirst()
            .orElse(null);
        if (selectedBudget == null) return;

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        double currentValue = selectedBudget.actualSpent() != null ? selectedBudget.actualSpent().doubleValue() : 0.0;
        JSpinner actualSpinner = new JSpinner(new SpinnerNumberModel(currentValue, 0.0, 9999999.0, 1.0));
        panel.add(new JLabel("Gasto Real (" + period + "):"));
        panel.add(actualSpinner);

        int result = showConfirmDialogWithIcons("Conciliar Presupuesto", panel);
        if (result == JOptionPane.OK_OPTION) {
            double actual = ((Number) actualSpinner.getValue()).doubleValue();
            budgetController.reconcileBudget(selectedBudget, java.math.BigDecimal.valueOf(actual));
            loadBudgetData("Mensual", currentYear);
        }
    }

    private void showBudgetChart() {
        int row = budgetTable.getSelectedRow();
        if (row < 0) {
            showMessageDialogWithIcon("Aviso", "Seleccione un año");
            return;
        }
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) budgetTable.getModel();
        String yearStr = (String) model.getValueAt(row, 0);
        int year = Integer.parseInt(yearStr);

        java.util.List<BudgetDto> budgets = budgetController.getMonthlyBudgets(year);

        org.jfree.data.category.DefaultCategoryDataset dataset = new org.jfree.data.category.DefaultCategoryDataset();
        for (BudgetDto b : budgets) {
            double estimated = b.estimatedBudget() != null ? b.estimatedBudget().doubleValue() : 0;
            double actual = b.actualSpent() != null ? b.actualSpent().doubleValue() : 0;
            dataset.addValue(estimated, "Presupuesto", b.period());
            dataset.addValue(actual, "Real", b.period());
            dataset.addValue(estimated - actual, "Diferencia", b.period());
        }

        org.jfree.chart.JFreeChart chart = org.jfree.chart.ChartFactory.createLineChart(
            "Resumen Anual " + year, "", "$",
            dataset, org.jfree.chart.plot.PlotOrientation.VERTICAL, true, true, false);

        chart.getCategoryPlot().getDomainAxis().setCategoryMargin(0.2);
        chart.getCategoryPlot().getDomainAxis().setMaximumCategoryLabelWidthRatio(0.8f);
        org.jfree.chart.ChartPanel chartPanel = new org.jfree.chart.ChartPanel(chart);
        javax.swing.JDialog chartDialog = new javax.swing.JDialog(this, "Resumen " + year, true);
        chartDialog.setSize(900, 500);
        chartDialog.setLocationRelativeTo(this);
        chartDialog.add(chartPanel);
        chartDialog.setVisible(true);
    }

    private JPanel createConfigurationPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane configTabs = new JTabbedPane();

        JList<String> unitsList = new JList<>();
        DefaultListModel<String> unitsModel = new DefaultListModel<>();
        unitsList.setModel(unitsModel);
        JPanel unitsPanel = createConfigListPanel(unitsModel, "units");

        JList<String> typesList = new JList<>();
        DefaultListModel<String> typesModel = new DefaultListModel<>();
        typesList.setModel(typesModel);
        JPanel typesPanel = createConfigListPanel(typesModel, "productTypes");

        JList<String> categoriesList = new JList<>();
        DefaultListModel<String> categoriesModel = new DefaultListModel<>();
        categoriesList.setModel(categoriesModel);
        JPanel categoriesPanel = createConfigListPanel(categoriesModel, "categories");

        configTabs.addTab("Unidades", createIcon(FontAwesomeSolid.RULER), unitsPanel);
        configTabs.addTab("Tipos de Producto", createIcon(FontAwesomeSolid.TAG), typesPanel);
        configTabs.addTab("Categorias", createIcon(FontAwesomeSolid.TAGS), categoriesPanel);
        configTabs.addTab("Backup", createIcon(FontAwesomeSolid.DATABASE), createBackupPanel());

        panel.add(configTabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBackupPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.add(new JLabel("Gestión de Backup de la Base de Datos"));
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(new JLabel("Crea y restaura copias de seguridad de tus datos."));
        infoPanel.add(Box.createVerticalStrut(20));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton backupBtn = new JButton("Crear Backup");
        backupBtn.setIcon(FontIcon.of(FontAwesomeSolid.DOWNLOAD, 16));
        backupBtn.setPreferredSize(new Dimension(160, 40));
        backupBtn.addActionListener(e -> createBackup());

        JButton restoreBtn = new JButton("Restaurar Backup");
        restoreBtn.setIcon(FontIcon.of(FontAwesomeSolid.UPLOAD, 16));
        restoreBtn.setPreferredSize(new Dimension(160, 40));
        restoreBtn.addActionListener(e -> restoreBackup());

        btnPanel.add(backupBtn);
        btnPanel.add(restoreBtn);

        JTextArea statusArea = new JTextArea(5, 40);
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        JScrollPane statusScroll = new JScrollPane(statusArea);

        panel.add(infoPanel, BorderLayout.NORTH);
        panel.add(btnPanel, BorderLayout.CENTER);
        panel.add(statusScroll, BorderLayout.SOUTH);

        return panel;
    }

    private void createBackup() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Backup");
        fileChooser.setFileFilter(new FileNameExtensionFilter("SQLite Database (*.db)", "db"));
        fileChooser.setSelectedFile(new java.io.File("groseries_backup_" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + ".db"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.nio.file.Path source = java.nio.file.Paths.get("groseries.db");
                java.nio.file.Path target = fileChooser.getSelectedFile().toPath();
                java.nio.file.Files.copy(source, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                showMessageDialogWithIcon("Backup Creado", "Backup guardado exitosamente en:\n" + target.toString());
            } catch (Exception ex) {
                showMessageDialogWithIcon("Error", "Error al crear backup: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void restoreBackup() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar Backup para Restaurar");
        fileChooser.setFileFilter(new FileNameExtensionFilter("SQLite Database (*.db)", "db"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            int confirm = showConfirmDialogWithIcons("Confirmar", "Al restaurar se sobrescribirán los datos actuales.\n¿Continuar?", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    DatabaseConnection.close();
                    java.nio.file.Path source = fileChooser.getSelectedFile().toPath();
                    java.nio.file.Path target = java.nio.file.Paths.get("groseries.db");
                    java.nio.file.Files.copy(source, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    DatabaseConnection.getInstance();
                    showMessageDialogWithIcon("Restauración Completa", "Backup restaurado exitosamente.\nReinicie la aplicación.");
                } catch (Exception ex) {
                    showMessageDialogWithIcon("Error", "Error al restaurar backup: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        }
    }

    private JPanel createConfigListPanel(DefaultListModel<String> model, String type) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JList<String> list = new JList<>(model);
        JScrollPane scrollPane = new JScrollPane(list);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField textField = new JTextField(20);
        btnPanel.add(textField);
        btnPanel.add(createButton("Agregar", e -> {
            String text = textField.getText().trim();
            if (!text.isEmpty()) {
                if (type.equals("units")) configurationController.addUnit(text);
                else if (type.equals("productTypes")) configurationController.addProductType(text);
                else configurationController.addCategory(text);
                textField.setText("");
                refreshConfigList(model, type);
            }
        }));
        btnPanel.add(createButton("Eliminar", e -> {
            int idx = list.getSelectedIndex();
            if (idx >= 0) {
                String item = model.getElementAt(idx);
                if (type.equals("units")) configurationController.deleteUnit(item);
                else if (type.equals("productTypes")) configurationController.deleteProductType(item);
                else configurationController.deleteCategory(item);
                refreshConfigList(model, type);
            }
        }));
        panel.add(btnPanel, BorderLayout.SOUTH);

        refreshConfigList(model, type);
        return panel;
    }

    private void refreshConfigList(DefaultListModel<String> model, String type) {
        model.clear();
        List<String> items;
        if (type.equals("units")) items = configurationController.getAllUnits();
        else if (type.equals("productTypes")) items = configurationController.getAllProductTypes();
        else items = configurationController.getAllCategories();

        for (String item : items) {
            model.addElement(item);
        }
    }

private JButton createButton(String text, java.awt.event.ActionListener action) {
        return createIconButton(text, null, action);
    }

    private JButton createIconButton(String text, FontAwesomeSolid icon, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        if (icon != null) {
            FontIcon fontIcon = FontIcon.of(icon, 16);
            fontIcon.setIconColor(java.awt.Color.WHITE);
            btn.setIcon(fontIcon);
        }
        btn.addActionListener(action);
        return btn;
    }

    private javax.swing.Icon createIcon(FontAwesomeSolid icon) {
        FontIcon fontIcon = FontIcon.of(icon, 16);
        fontIcon.setIconColor(java.awt.Color.WHITE);
        return fontIcon;
    }

    private int showConfirmDialogWithIcons(String title, Object message, int optionType) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        if (message instanceof String) {
            panel.add(new JLabel((String) message), BorderLayout.CENTER);
        } else if (message instanceof JPanel) {
            panel.add((JPanel) message, BorderLayout.CENTER);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton okBtn = new JButton("Aceptar");
        JButton cancelBtn = new JButton("Cancelar");
        JButton yesBtn = new JButton("Si");
        JButton noBtn = new JButton("No");

        FontIcon checkIcon = FontIcon.of(FontAwesomeSolid.CHECK, 18);
        checkIcon.setIconColor(new java.awt.Color(0, 180, 0));
        okBtn.setIcon(checkIcon);

        FontIcon timesIcon = FontIcon.of(FontAwesomeSolid.TIMES, 18);
        timesIcon.setIconColor(java.awt.Color.RED);
        cancelBtn.setIcon(timesIcon);
        noBtn.setIcon(timesIcon);

        FontIcon yesIcon = FontIcon.of(FontAwesomeSolid.CHECK, 18);
        yesIcon.setIconColor(new java.awt.Color(0, 180, 0));
        yesBtn.setIcon(yesIcon);

        final int[] result = {JOptionPane.CLOSED_OPTION};
        final JDialog dialog = new JDialog(this, title, true);
        okBtn.addActionListener(e -> { result[0] = JOptionPane.OK_OPTION; dialog.dispose(); });
        cancelBtn.addActionListener(e -> { result[0] = JOptionPane.CANCEL_OPTION; dialog.dispose(); });
        yesBtn.addActionListener(e -> { result[0] = JOptionPane.YES_OPTION; dialog.dispose(); });
        noBtn.addActionListener(e -> { result[0] = JOptionPane.NO_OPTION; dialog.dispose(); });

        if (optionType == JOptionPane.YES_NO_OPTION) {
            btnPanel.add(yesBtn);
            btnPanel.add(noBtn);
        } else {
            btnPanel.add(okBtn);
            btnPanel.add(cancelBtn);
        }
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.getContentPane().add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        return result[0];
    }

    private int showConfirmDialogWithIcons(String title, Object message) {
        return showConfirmDialogWithIcons(title, message, JOptionPane.OK_CANCEL_OPTION);
    }

    private void showMessageDialogWithIcon(String title, Object message) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel(message.toString()), BorderLayout.CENTER);

        JButton okBtn = new JButton("Aceptar");
        FontIcon checkIcon = FontIcon.of(FontAwesomeSolid.CHECK, 18);
        checkIcon.setIconColor(new java.awt.Color(0, 180, 0));
        okBtn.setIcon(checkIcon);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.add(okBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, title, true);
        dialog.getContentPane().add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        okBtn.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void loadAllData() {
        loadStores();
        loadProducts();
        loadLists();
        loadMasterList();
        if (reconcileBtn != null) reconcileBtn.setVisible(false);
        if (chartBtn != null) chartBtn.setVisible(false);
    }

    private void loadStores() {
        List<StoreDto> stores = storeController.getAllStores();
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) storesTable.getModel();
        model.setRowCount(0);
        for (StoreDto s : stores) {
            model.addRow(new Object[]{s.name(), s.color()});
        }
    }

    private Long findStoreIdByName(String name) {
        return storeController.getAllStores().stream()
            .filter(s -> s.name().equals(name))
            .findFirst()
            .map(StoreDto::id)
            .orElse(null);
    }

    private void showStoreDialog(StoreDto existing) {
        JTextField nameField = new JTextField(20);

        final String[] selectedColor = {existing != null ? existing.color() : "#FF0000"};

        JLabel colorPreviewLabel = new JLabel(selectedColor[0]);
        colorPreviewLabel.setOpaque(true);
        colorPreviewLabel.setBackground(Color.decode(selectedColor[0]));
        colorPreviewLabel.setForeground(Color.BLACK);
        colorPreviewLabel.setHorizontalAlignment(SwingConstants.CENTER);
        colorPreviewLabel.setPreferredSize(new Dimension(80, 25));

        JButton colorButton = new JButton("Cambiar");
        colorButton.addActionListener(e -> {
            Color color = JColorChooser.showDialog(this, "Seleccionar Color",
                Color.decode(selectedColor[0]));
            if (color != null) {
                selectedColor[0] = String.format("#%06X", color.getRGB() & 0xFFFFFF);
                colorPreviewLabel.setText(selectedColor[0]);
                colorPreviewLabel.setBackground(color);
            }
        });

        JPanel colorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        colorPanel.add(colorPreviewLabel);
        colorPanel.add(colorButton);

        JPanel panel = new JPanel(new GridLayout(3, 1, 5, 5));
        panel.add(new JLabel("Nombre:"));
        panel.add(nameField);
        panel.add(colorPanel);

        if (existing != null) {
            nameField.setText(existing.name());
            selectedColor[0] = existing.color();
            colorPreviewLabel.setText(existing.color());
            colorPreviewLabel.setBackground(Color.decode(existing.color()));
        }

        int result = showConfirmDialogWithIcons(existing == null ? "Nueva Tienda" : "Editar Tienda", panel);
        if (result == JOptionPane.OK_OPTION) {
            StoreDto dto = new StoreDto(existing != null ? existing.id() : null, nameField.getText().trim(),
                selectedColor[0]);
            if (existing == null) storeController.createStore(dto);
            else storeController.updateStore(existing.id(), dto);
            loadStores();
            loadProducts();
            loadLists();
        }
    }

    private void editSelectedStore() {
        if (selectedStoreId == null) return;
        StoreDto store = storeController.getStoreById(selectedStoreId);
        showStoreDialog(store);
    }

    private void deleteSelectedStore() {
        if (selectedStoreId == null) return;
        int confirm = showConfirmDialogWithIcons("Confirmar", "\u00bfEliminar esta tienda?");
        if (confirm == JOptionPane.YES_OPTION) {
            storeController.deleteStore(selectedStoreId);
            selectedStoreId = null;
            loadStores();
            loadProducts();
            loadLists();
        }
    }

    private void loadProducts() {
        allProducts = productController.getAllProducts();
        java.util.List<String> storeNames = new java.util.ArrayList<>();
        storeNames.add("Todas");
        for (ProductDto p : allProducts) {
            if (!storeNames.contains(p.storeName())) {
                storeNames.add(p.storeName());
            }
        }
        storeFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(storeNames.toArray(new String[0])));
        filterProducts();
    }

    private String lastUsedStore = null;
    private String lastUsedUnit = null;
    private String lastUsedType = null;
    private String lastUsedCategory = null;

    private <T> JComboBox<T> createSearchableCombo(List<T> items, java.util.function.Function<T, String> displayMapper) {
        DefaultComboBoxModel<T> model = new DefaultComboBoxModel<>(items.toArray((T[]) java.lang.reflect.Array.newInstance(items.get(0).getClass(), 0)));
        JComboBox<T> combo = new JComboBox<>(model);
        combo.setEditable(true);
        combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                if (value == null) {
                    setText("");
                } else if (value instanceof String) {
                    setText((String) value);
                } else {
                    setText(displayMapper.apply((T) value));
                }
                return this;
            }
        });
        JTextField editor = (JTextField) combo.getEditor().getEditorComponent();
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = editor.getText().toLowerCase();
                combo.hidePopup();
                model.removeAllElements();
                for (T item : items) {
                    if (displayMapper.apply(item).toLowerCase().contains(text)) {
                        model.addElement(item);
                    }
                }
                if (model.getSize() == 0) {
                    for (T item : items) {
                        model.addElement(item);
                    }
                    editor.setText("");
                }
                combo.showPopup();
            }
        });
        combo.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                Object item = e.getItem();
                if (item != null && item.getClass() == items.get(0).getClass()) {
                    SwingUtilities.invokeLater(() -> {
                        editor.setText(displayMapper.apply((T) item));
                        editor.selectAll();
                    });
                }
            }
        });
        return combo;
    }

    private void showProductDialog(ProductDto existing) {
        List<StoreDto> stores = storeController.getAllStores();
        if (stores.isEmpty()) {
            showMessageDialogWithIcon("Aviso", "Primero cree una tienda");
            return;
        }

        List<String> units = configurationController.getAllUnits();
        if (units.isEmpty()) units = List.of("Pieza", "Paquete", "Blister", "Caja", "Tarima", "Kilogramo", "Gramo", "Litro", "Mililitro");

        List<String> types = configurationController.getAllProductTypes();
        if (types.isEmpty()) types = List.of("Recurrente", "Fijo");

        List<String> categories = configurationController.getAllCategories();
        if (categories.isEmpty()) categories = List.of("General", "Alimentos", "Bebidas", "Limpieza", "Higiene", "Otro");

        JComboBox<StoreDto> storeCombo = createSearchableCombo(stores, s -> s.name());
        JComboBox<String> unitCombo = createSearchableCombo(units, s -> s);
        JComboBox<String> typeCombo = createSearchableCombo(types, s -> s);
        JComboBox<String> categoryCombo = createSearchableCombo(categories, s -> s);

        JTextField nameField = new JTextField(20);
        JSpinner priceSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100000.0, 0.5));

        if (existing != null) {
            nameField.setText(existing.name());
            categoryCombo.setSelectedItem(existing.category() != null ? existing.category() : "");
            priceSpinner.setValue(existing.currentPrice() != null ? existing.currentPrice().doubleValue() : 0.0);
            for (int i = 0; i < stores.size(); i++) {
                if (stores.get(i).id().equals(existing.storeId())) {
                    storeCombo.setSelectedIndex(i);
                    break;
                }
            }
            unitCombo.setSelectedItem(existing.unit());
            typeCombo.setSelectedItem(existing.productType());
        } else {
            if (lastUsedStore != null) {
                for (int i = 0; i < stores.size(); i++) {
                    if (stores.get(i).name().equals(lastUsedStore)) {
                        storeCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
            if (lastUsedUnit != null) unitCombo.setSelectedItem(lastUsedUnit);
            if (lastUsedType != null) typeCombo.setSelectedItem(lastUsedType);
            if (lastUsedCategory != null) categoryCombo.setSelectedItem(lastUsedCategory);
        }

        ((JTextField) storeCombo.getEditor().getEditorComponent()).setText(storeCombo.getSelectedItem() != null ? stores.stream().filter(s -> s.id().equals(((StoreDto) storeCombo.getSelectedItem()).id())).findFirst().map(s -> s.name()).orElse("") : "");

        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.add(new JLabel("Tienda:")); panel.add(storeCombo);
        panel.add(new JLabel("Nombre:")); panel.add(nameField);
        panel.add(new JLabel("Unidad:")); panel.add(unitCombo);
        panel.add(new JLabel("Tipo:")); panel.add(typeCombo);
        panel.add(new JLabel("Categoria:")); panel.add(categoryCombo);
        panel.add(new JLabel("Precio Inicial:")); panel.add(priceSpinner);

        JCheckBox saveAndCreateCheck = new JCheckBox("Guardar y crear otro");
        saveAndCreateCheck.setMnemonic(KeyEvent.VK_G);
        JPanel checkboxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        checkboxPanel.add(saveAndCreateCheck);

        JPanel contentPanel = new JPanel(new BorderLayout(5, 5));
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.add(checkboxPanel, BorderLayout.SOUTH);

        InputMap im = contentPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = contentPanel.getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK), "saveAndCreate");
        am.put("saveAndCreate", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) { saveAndCreateCheck.setSelected(true); }
        });

        nameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !e.isControlDown()) {
                    e.consume();
                    storeCombo.requestFocus();
                }
            }
        });

        String title = existing == null ? "Nuevo Producto" : "Editar Producto";
        int result = showConfirmDialogWithIcons(title, contentPanel);

        if (result == JOptionPane.OK_OPTION) {
            Object selectedStoreObj = storeCombo.getSelectedItem();
            StoreDto selectedStore = null;
            if (selectedStoreObj instanceof StoreDto) {
                selectedStore = (StoreDto) selectedStoreObj;
            } else if (selectedStoreObj instanceof String) {
                String selectedName = ((String) selectedStoreObj).trim();
                for (StoreDto s : stores) {
                    if (s.name().equalsIgnoreCase(selectedName)) {
                        selectedStore = s;
                        break;
                    }
                }
            }
            if (selectedStore == null) {
                showMessageDialogWithIcon("Error", "Seleccione una tienda válida de la lista");
                SwingUtilities.invokeLater(() -> showProductDialog(existing));
                return;
            }
            String unit = (String) unitCombo.getSelectedItem();
            String type = (String) typeCombo.getSelectedItem();
            String category = (String) categoryCombo.getSelectedItem();
            double price = ((Number) priceSpinner.getValue()).doubleValue();

            if (nameField.getText().trim().isEmpty()) {
                showMessageDialogWithIcon("Error", "El nombre del producto es obligatorio");
                SwingUtilities.invokeLater(() -> showProductDialog(existing));
                return;
            }

            lastUsedStore = selectedStore.name();
            lastUsedUnit = unit;
            lastUsedType = type;
            lastUsedCategory = category;

            ProductDto dto = new ProductDto(existing != null ? existing.id() : null,
                selectedStore.id(), selectedStore.name(), nameField.getText().trim(),
                null, unit, type, category,
                BigDecimal.valueOf(price));

            try {
                if (existing == null) productController.createProduct(dto);
                else productController.updateProduct(existing.id(), dto);
                loadProducts();
                if (existing == null && saveAndCreateCheck.isSelected()) {
                    nameField.setText("");
                    priceSpinner.setValue(0.0);
                    SwingUtilities.invokeLater(() -> showProductDialog(null));
                }
            } catch (Exception ex) {
                showMessageDialogWithIcon("Error", "Error al guardar: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void editSelectedProduct() {
        if (selectedProductId == null) return;
        ProductDto product = productController.getProductById(selectedProductId);
        showProductDialog(product);
    }

    private void deleteSelectedProduct() {
        if (selectedProductId == null) return;
        int confirm = showConfirmDialogWithIcons("Confirmar", "\u00bfEliminar este producto?", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            productController.deleteProduct(selectedProductId);
            selectedProductId = null;
            loadProducts();
        }
    }

    private void showPriceHistoryDialog(Long productId) {
        ProductDto product = productController.getProductById(productId);
        List<PriceHistoryDto> history = productController.getPriceHistory(productId);

        String[] columns = {"Fecha", "Precio"};
        JTable historyTable = new JTable(new javax.swing.table.DefaultTableModel(new Object[0][2], columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) historyTable.getModel();
        for (PriceHistoryDto p : history) {
            model.addRow(new Object[]{p.effectiveDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), String.format("$%.2f", p.price())});
        }

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Historial de Precios: " + product.name()), BorderLayout.NORTH);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

JButton addPriceBtn = new JButton("Agregar Precio");
        addPriceBtn.addActionListener(e -> {
            JSpinner priceSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100000.0, 0.5));
            JSpinner.NumberEditor editor = new JSpinner.NumberEditor(priceSpinner, "0.00");
            priceSpinner.setEditor(editor);

            JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
            dateSpinner.setValue(new java.util.Date());
            dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy"));

            JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
            inputPanel.add(new JLabel("Precio:")); inputPanel.add(priceSpinner);
            inputPanel.add(new JLabel("Fecha:")); inputPanel.add(dateSpinner);

            int result = showConfirmDialogWithIcons("Agregar Precio", inputPanel);
            if (result == JOptionPane.OK_OPTION) {
                double priceVal = ((Number) priceSpinner.getValue()).doubleValue();
                if (priceVal <= 0) {
                    showMessageDialogWithIcon("Error", "El precio debe ser mayor a 0");
                    return;
                }
                LocalDate dateVal;
                try {
                    java.util.Date date = (java.util.Date) dateSpinner.getValue();
                    dateVal = date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                } catch (Exception ex) {
                    dateVal = LocalDate.now();
                }
                productController.addPrice(productId, BigDecimal.valueOf(priceVal), dateVal);
                loadProducts();
                List<PriceHistoryDto> newHistory = productController.getPriceHistory(productId);
                model.setRowCount(0);
                for (PriceHistoryDto p : newHistory) {
                    model.addRow(new Object[]{p.effectiveDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), String.format("$%.2f", p.price())});
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(addPriceBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel, "Historial de Precios", JOptionPane.PLAIN_MESSAGE);
    }

    private void loadLists() {
        List<GroceryListDto> lists = groceryListController.getAllLists();
        java.util.Collections.reverse(lists);
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) listsTable.getModel();
        model.setRowCount(0);
        listIds.clear();
        for (GroceryListDto l : lists) {
            listIds.add(l.id());
            model.addRow(new Object[]{
                l.storeName(), l.name(), l.month(),
                l.itemCount(), String.format("$%.2f", l.estimatedTotal())
            });
        }
    }

    private void loadSearchResults(List<GroceryListDto> lists) {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) listsTable.getModel();
        model.setRowCount(0);
        listIds.clear();
        for (GroceryListDto l : lists) {
            listIds.add(l.id());
            model.addRow(new Object[]{
                l.storeName(), l.name(), l.month(),
                l.itemCount(), String.format("$%.2f", l.estimatedTotal())
            });
        }
    }

    private Long getListIdAtRow(int row) {
        if (row < 0 || row >= listIds.size()) return null;
        return listIds.get(row);
    }

    private void showListDialog(GroceryListDto existing) {
        List<StoreDto> stores = storeController.getAllStores();
        if (stores.isEmpty()) {
            showMessageDialogWithIcon("Aviso", "Primero cree una tienda");
            return;
        }

        JComboBox<StoreDto> storeCombo = new JComboBox<>(stores.toArray(new StoreDto[0]));
        storeCombo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                if (value instanceof StoreDto) {
                    StoreDto store = (StoreDto) value;
                    setText(store.name());
                } else {
                    setText(value == null ? "" : value.toString());
                }
                return this;
            }
        });
        JTextField nameField = new JTextField(20);
        JComboBox<String> monthCombo = new JComboBox<>(new String[]{
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        });
        monthCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        if (existing != null) {
            nameField.setText(existing.name());
            for (int i = 0; i < stores.size(); i++) {
                if (stores.get(i).id().equals(existing.storeId())) {
                    storeCombo.setSelectedIndex(i);
                    break;
                }
            }
            if (existing.month() != null) {
                monthCombo.setSelectedIndex(existing.month().getMonthValue() - 1);
            }
        }

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Tienda:")); panel.add(storeCombo);
        panel.add(new JLabel("Nombre:")); panel.add(nameField);
        panel.add(new JLabel("Mes:")); panel.add(monthCombo);

        int result = showConfirmDialogWithIcons(existing == null ? "Nueva Lista" : "Editar Lista", panel);
        if (result == JOptionPane.OK_OPTION) {
            Object selectedStoreObj = storeCombo.getSelectedItem();
            if (!(selectedStoreObj instanceof StoreDto)) {
                showMessageDialogWithIcon("Error", "Seleccione una tienda válida de la lista");
                SwingUtilities.invokeLater(() -> showListDialog(existing));
                return;
            }
            StoreDto selectedStore = (StoreDto) selectedStoreObj;
            String monthStr = (String) monthCombo.getSelectedItem();
            int monthIndex = java.util.Arrays.asList(new String[]{"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"}).indexOf(monthStr) + 1;
            YearMonth ym = YearMonth.of(LocalDate.now().getYear(), monthIndex);
            GroceryListDto dto = new GroceryListDto(existing != null ? existing.id() : null, selectedStore.id(), selectedStore.name(),
                nameField.getText().trim(), ym, existing != null && existing.completed(), existing != null ? existing.itemCount() : 0, existing != null ? existing.estimatedTotal() : java.math.BigDecimal.ZERO);
            if (existing == null) {
                GroceryListDto created = groceryListController.createList(dto);
                loadLists();
                showRecurrentProductsDialog(created);
            } else {
                groceryListController.updateList(dto.id(), dto);
                loadLists();
            }
        }
    }

    private void showRecurrentProductsDialog(GroceryListDto list) {
        List<ProductDto> recurrentProducts = productController.getRecurrentProductsByStore(list.storeId());
        if (recurrentProducts.isEmpty()) return;

        java.util.List<java.util.AbstractMap.SimpleEntry<ProductDto, Boolean>> productsWithSelection = new java.util.ArrayList<>();
        for (ProductDto p : recurrentProducts) {
            productsWithSelection.add(new java.util.AbstractMap.SimpleEntry<>(p, true));
        }

        javax.swing.table.DefaultTableModel tableModel = new javax.swing.table.DefaultTableModel(
            new Object[0][3], new String[]{"", "Producto", "Precio"}) {
            @Override public boolean isCellEditable(int row, int col) { return col == 0; }
            @Override public Class<?> getColumnClass(int col) { return col == 0 ? Boolean.class : String.class; }
        };

        JTable productTable = new JTable(tableModel);
        productTable.setRowHeight(25);
        productTable.getColumn("").setWidth(30);
        productTable.getColumn("").setMaxWidth(30);
        productTable.getColumn("Producto").setWidth(250);
        productTable.getColumn("Precio").setWidth(80);
        productTable.getColumn("Precio").setMaxWidth(80);

        for (int i = 0; i < productsWithSelection.size(); i++) {
            ProductDto p = productsWithSelection.get(i).getKey();
            tableModel.addRow(new Object[]{true, p.name(), p.currentPrice() != null ? String.format("$%.2f", p.currentPrice()) : "$0.00"});
        }

        JCheckBox selectAllCheck = new JCheckBox("Seleccionar Todos", true);
        selectAllCheck.addActionListener(e -> {
            boolean selected = selectAllCheck.isSelected();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(selected, i, 0);
            }
        });

        JPanel selectionPanel = new JPanel(new BorderLayout(5, 5));
        selectionPanel.add(selectAllCheck, BorderLayout.NORTH);
        selectionPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        int result = showConfirmDialogWithIcons("Productos Recurrentes para " + list.name(), selectionPanel);
        if (result == JOptionPane.OK_OPTION) {
            for (int i = 0; i < productsWithSelection.size(); i++) {
                Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
                if (selected) {
                    groceryListController.addItem(list.id(), productsWithSelection.get(i).getKey().id(), 1);
                }
            }
            loadItems();
            loadLists();
        }
    }

    private void editSelectedList() {
        if (selectedListId == null) return;
        GroceryListDto list = groceryListController.getListById(selectedListId);
        showListDialog(list);
    }

    private void deleteSelectedList() {
        if (selectedListId == null) return;
        int confirm = showConfirmDialogWithIcons("Confirmar", "\u00bfEliminar esta lista?", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            groceryListController.deleteList(selectedListId);
            selectedListId = null;
            loadLists();
        }
    }

    private void updateStreakLabel(JLabel label) {
        if (selectedListId == null) {
            label.setText("");
            return;
        }
        GroceryListDto list = groceryListController.getListById(selectedListId);
        if (list != null) {
            int streak = groceryListController.getCompletedListStreak(list.storeId());
            int total = groceryListController.getTotalCompletedLists(list.storeId());
            if (streak > 0) {
                label.setText("<html><b>Racha:</b> " + streak + " listas | <b>Total completadas:</b> " + total + "</html>");
            } else {
                label.setText("<html><b>Total completadas:</b> " + total + "</html>");
            }
        }
    }

    public void exportSelectedListToPdf() {
        if (selectedListId == null) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (!path.endsWith(".pdf")) path += ".pdf";
            GroceryListDto list = groceryListController.getListById(selectedListId);
            List<GroceryItemDto> items = groceryListController.getItemsByListId(selectedListId);
            try {
                pdfExportService.exportGroceryList(list, items, path);
                showMessageDialogWithIcon("PDF", "PDF exportado: " + path);
            } catch (Exception e) {
                showMessageDialogWithIcon("Error", "Error al exportar: " + e.getMessage());
            }
        }
    }

    private void loadItems() {
        if (selectedListId == null) {
            itemsTableModel.setRowCount(0);
            itemsIds.clear();
            return;
        }
        List<GroceryItemDto> items = groceryListController.getItemsByListId(selectedListId);
        itemsTableModel.setRowCount(0);
        itemsIds.clear();
        for (GroceryItemDto item : items) {
            itemsIds.add(item.id());
            double total = 0;
            if (item.currentPrice() != null) {
                total = item.currentPrice().doubleValue() * item.quantity();
            }
            itemsTableModel.addRow(new Object[]{
                item.productName(), item.quantity(), item.unit(),
                item.currentPrice() != null ? String.format("$%.2f", item.currentPrice()) : "$0.00",
                String.format("$%.2f", total),
                null, null
            });
        }
    }

    private void performUndo() {
        if (selectedListId == null) {
            showMessageDialogWithIcon("Aviso", "Seleccione una lista primero");
            return;
        }
        var op = undoStack.undo(null);
        if (op == null) {
            showMessageDialogWithIcon("Aviso", "No hay acciones para deshacer");
            return;
        }
        switch (op.type) {
            case ADD:
                groceryListController.undoAddItem(op.listId, op.productId);
                loadItems();
                loadLists();
                break;
            case REMOVE:
                groceryListController.undoRemoveItem(op.listId, op.productId, op.previousProductName, op.quantity, op.unit);
                loadItems();
                loadLists();
                break;
            case UPDATE_QUANTITY:
                groceryListController.undoUpdateQuantity(op.itemId, op.quantity, op.unit);
                loadItems();
                loadLists();
                break;
        }
    }

    private void showAddItemDialog() {
        if (selectedListId == null) return;
        GroceryListDto currentList = groceryListController.getListById(selectedListId);
        if (currentList == null) return;
        Long storeId = currentList.storeId();

        List<ProductDto> allProducts = productController.getAllProducts();
        if (allProducts.isEmpty()) {
            showMessageDialogWithIcon("Aviso", "Primero cree productos");
            return;
        }

        java.util.Set<Long> existingProductIds = new java.util.HashSet<>();
        List<GroceryItemDto> existingItems = groceryListController.getItemsByListId(selectedListId);
        for (GroceryItemDto item : existingItems) {
            existingProductIds.add(item.productId());
        }

        JTextField searchField = new JTextField(20);
        javax.swing.table.DefaultTableModel addItemModel = new javax.swing.table.DefaultTableModel(
            new Object[0][4], new String[]{"Producto", "Frecuencia", "Precio", ""}) {
            @Override public boolean isCellEditable(int row, int col) { return col == 3; }
            @Override public Object getValueAt(int row, int col) { return col < 3 ? super.getValueAt(row, col) : null; }
            @Override public void setValueAt(Object value, int row, int col) { }
        };
        JTable addItemTable = new JTable(addItemModel);
        addItemTable.setRowHeight(25);
        addItemTable.getColumn("Frecuencia").setWidth(80);
        addItemTable.getColumn("Frecuencia").setMaxWidth(80);
        addItemTable.getColumn("Precio").setWidth(80);
        addItemTable.getColumn("Precio").setMaxWidth(80);
        addItemTable.getColumn("").setWidth(40);
        addItemTable.getColumn("").setMaxWidth(40);
        addItemTable.getColumn("").setCellRenderer(new javax.swing.table.TableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JButton btn = new JButton("+");
                btn.setOpaque(true);
                btn.setMargin(new java.awt.Insets(0, 0, 0, 0));
                return btn;
            }
        });

        java.util.List<ProductDto> filteredProducts = new java.util.ArrayList<>();

        java.util.function.Consumer<String> filter = query -> {
            filteredProducts.clear();
            for (ProductDto p : allProducts) {
                if (!existingProductIds.contains(p.id()) && p.storeId().equals(storeId) && (query.isEmpty() || p.name().toLowerCase().contains(query.toLowerCase()))) {
                    filteredProducts.add(p);
                }
            }
            addItemModel.setRowCount(0);
            for (ProductDto p : filteredProducts) {
                int freq = groceryListController.getPurchaseFrequencyByStore(p.id(), p.storeId());
                String freqLabel = freq > 0 ? freq + "x" : "-";
                addItemModel.addRow(new Object[]{p.name(), freqLabel, p.currentPrice() != null ? String.format("$%.2f", p.currentPrice()) : "$0.00", null});
            }
        };

        filter.accept("");

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter.accept(searchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter.accept(searchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter.accept(searchField.getText()); }
        });

        JPanel dialogPanel = new JPanel(new BorderLayout(5, 5));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Buscar:"));
        searchPanel.add(searchField);
        dialogPanel.add(searchPanel, BorderLayout.NORTH);
        dialogPanel.add(new JScrollPane(addItemTable), BorderLayout.CENTER);

        JDialog dialog = new JDialog(this, "Agregar Item", true);
        dialog.setContentPane(dialogPanel);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(null);

        class AddItemEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
            private JButton addBtn = new JButton("+");
            public AddItemEditor() {
                addBtn.addActionListener(e -> {
                    System.out.println("AddItemEditor clicked! row=" + addItemTable.getSelectedRow());
                    int row = addItemTable.getSelectedRow();
                    if (row >= 0) {
                        String name = (String) addItemModel.getValueAt(row, 0);
                        System.out.println("Adding: " + name);
                        ProductDto product = allProducts.stream().filter(p -> p.name().equals(name)).findFirst().orElse(null);
                        if (product != null) {
                            dialog.dispose();
                            JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
                            JPanel qtyPanel = new JPanel(new GridLayout(1, 2, 5, 5));
                            qtyPanel.add(new JLabel("Cantidad:")); qtyPanel.add(qtySpinner);
                            int r = showConfirmDialogWithIcons("Cantidad para " + product.name(), qtyPanel);
                            if (r == JOptionPane.OK_OPTION) {
                                int qty = (Integer) qtySpinner.getValue();
                                groceryListController.addItem(selectedListId, product.id(), qty);
                                loadItems();
                                loadLists();
                            }
                        }
                    }
                    fireEditingStopped();
                });
                addBtn.setMargin(new java.awt.Insets(0, 0, 0, 0));
            }
            public java.awt.Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                System.out.println("getTableCellEditorComponent called");
                return addBtn;
            }
            public Object getCellEditorValue() { return "+"; }
        }
        addItemTable.getColumn("").setCellEditor(new AddItemEditor());

        dialog.setVisible(true);
    }

    private void loadMasterList() {
        List<MasterListSummaryDto> summaries = masterListController.getMasterLists();
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) masterTable.getModel();
        model.setRowCount(0);
        for (MasterListSummaryDto s : summaries) {
            model.addRow(new Object[]{
                s.month(), s.storeNames(),
                s.total() != null ? String.format("$%.2f", s.total()) : "$0.00"
            });
        }
    }

    private void showMasterListDetail() {
        int row = masterTable.getSelectedRow();
        if (row < 0) {
            showMessageDialogWithIcon("Aviso", "Seleccione un mes");
            return;
        }
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) masterTable.getModel();
        String monthYear = (String) model.getValueAt(row, 0);
        String[] parts = monthYear.split(" ");
        String month = parts[0];
        int year = Integer.parseInt(parts[1]);

        MasterListDetailDto detail = masterListController.getMasterListDetail(month, year);
        if (detail.stores().isEmpty()) {
            showMessageDialogWithIcon("Aviso", "No hay datos para este mes");
            return;
        }

        JDialog dialog = new JDialog(this, "Detalle: " + monthYear, true);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Lista Maestra - " + monthYear);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel carouselPanel = new JPanel(new CardLayout());
        CardLayout cardLayout = (CardLayout) carouselPanel.getLayout();

        for (int i = 0; i < detail.stores().size(); i++) {
            MasterListDetailDto.StoreItemsDto store = detail.stores().get(i);
            JPanel storePanel = createStoreItemsPanel(store);
            carouselPanel.add(storePanel, String.valueOf(i));
        }

        JPanel navPanel = new JPanel(new FlowLayout());
        JButton prevBtn = new JButton("<< Anterior");
        JButton nextBtn = new JButton("Siguiente >>");
        JLabel storeLabel = new JLabel("1 / " + detail.stores().size());

        final int[] currentIndex = {0};
        prevBtn.addActionListener(e -> {
            if (currentIndex[0] > 0) {
                currentIndex[0]--;
                cardLayout.show(carouselPanel, String.valueOf(currentIndex[0]));
                storeLabel.setText((currentIndex[0] + 1) + " / " + detail.stores().size());
            }
        });
        nextBtn.addActionListener(e -> {
            if (currentIndex[0] < detail.stores().size() - 1) {
                currentIndex[0]++;
                cardLayout.show(carouselPanel, String.valueOf(currentIndex[0]));
                storeLabel.setText((currentIndex[0] + 1) + " / " + detail.stores().size());
            }
        });

        navPanel.add(prevBtn);
        navPanel.add(storeLabel);
        navPanel.add(nextBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        BigDecimal grandTotal = detail.stores().stream()
            .map(MasterListDetailDto.StoreItemsDto::storeTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        JLabel totalLabel = new JLabel("TOTAL: " + String.format("$%.2f", grandTotal));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        bottomPanel.add(totalLabel, BorderLayout.EAST);

        mainPanel.add(carouselPanel, BorderLayout.CENTER);
        mainPanel.add(navPanel, BorderLayout.SOUTH);
        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    private JPanel createStoreItemsPanel(MasterListDetailDto.StoreItemsDto store) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(store.storeName() + " - " + store.listName()));

        String[] columns = {"Producto", "Cantidad", "Unidad", "Precio", "Total"};
        javax.swing.table.DefaultTableModel tableModel = new javax.swing.table.DefaultTableModel(new Object[0][5], columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(25);

        for (MasterListDetailDto.ItemDetailDto item : store.items()) {
            tableModel.addRow(new Object[]{
                item.productName(), item.quantity(), item.unit(),
                item.price() != null ? String.format("$%.2f", item.price()) : "$0.00",
                item.total() != null ? String.format("$%.2f", item.total()) : "$0.00"
            });
        }

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel storeTotalLabel = new JLabel("Total Tienda: " + String.format("$%.2f", store.storeTotal()));
        storeTotalLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(storeTotalLabel, BorderLayout.SOUTH);

        return panel;
    }

    private void exportMasterListToPdf() {
        int row = masterTable.getSelectedRow();
        if (row < 0) {
            showMessageDialogWithIcon("Aviso", "Seleccione un mes");
            return;
        }
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) masterTable.getModel();
        String monthYear = (String) model.getValueAt(row, 0);
        String[] parts = monthYear.split(" ");
        String month = parts[0];
        int year = Integer.parseInt(parts[1]);

        MasterListDetailDto detail = masterListController.getMasterListDetail(month, year);

        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (!path.endsWith(".pdf")) path += ".pdf";
            try {
                pdfExportService.exportMasterListDetailToPdf(detail, path);
                showMessageDialogWithIcon("PDF", "PDF exportado: " + path);
            } catch (Exception e) {
                showMessageDialogWithIcon("Error", "Error al exportar: " + e.getMessage());
            }
        }
    }

    private void exportMasterListToExcel() {
        int row = masterTable.getSelectedRow();
        if (row < 0) {
            showMessageDialogWithIcon("Aviso", "Seleccione un mes");
            return;
        }
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) masterTable.getModel();
        String monthYear = (String) model.getValueAt(row, 0);
        String[] parts = monthYear.split(" ");
        String month = parts[0];
        int year = Integer.parseInt(parts[1]);

        MasterListDetailDto detail = masterListController.getMasterListDetail(month, year);

        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Excel Files", "xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (!path.endsWith(".xlsx")) path += ".xlsx";
            try {
                excelExportService.exportMasterListToExcel(null, java.util.List.of(detail), path);
                JOptionPane.showMessageDialog(this, "Excel exportado: " + path);
            } catch (Exception e) {
                showMessageDialogWithIcon("Error", "Error al exportar: " + e.getMessage());
            }
        }
    }

    private void deleteSelectedMasterList() {
        int row = masterTable.getSelectedRow();
        if (row < 0) {
            showMessageDialogWithIcon("Aviso", "Seleccione un mes");
            return;
        }
        int confirm = showConfirmDialogWithIcons("Confirmar", "\u00bfEliminar todas las listas de este mes?", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) masterTable.getModel();
            String monthYear = (String) model.getValueAt(row, 0);
            String[] parts = monthYear.split(" ");
            String month = parts[0];
            int year = Integer.parseInt(parts[1]);
            masterListController.deleteMasterList(month, year);
            loadMasterList();
        }
    }

    private void suggestRolloverFromMasterList() {
        int row = masterTable.getSelectedRow();
        if (row < 0) {
            showMessageDialogWithIcon("Aviso", "Seleccione un mes de la lista maestra");
            return;
        }
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) masterTable.getModel();
        String monthYear = (String) model.getValueAt(row, 0);
        String[] parts = monthYear.split(" ");
        String month = parts[0];
        int year = Integer.parseInt(parts[1]);

        Long masterListId = masterListController.getGroceryListIdForMasterList(month, year);
        if (masterListId == null) {
            showMessageDialogWithIcon("Aviso", "No hay datos para este mes");
            return;
        }

        java.time.YearMonth ym = java.time.YearMonth.of(year, getMonthFromSpanish(month));
        BigDecimal suggested = budgetController.getSuggestedRollover(year, ym.getMonthValue(), masterListId);
        if (suggested.compareTo(BigDecimal.ZERO) > 0) {
            showMessageDialogWithIcon("RollOver Sugerido",
                String.format("Para %s se sugiere agregar: $%.2f\n(según la lista maestra seleccionada)", monthYear, suggested));
        } else {
            showMessageDialogWithIcon("RollOver", "No hay rollover sugerido para este mes");
        }
    }

    private java.time.Month getMonthFromSpanish(String month) {
        String m = month.toLowerCase();
        if (m.equals("enero") || m.equals("january")) return java.time.Month.JANUARY;
        if (m.equals("febrero") || m.equals("february")) return java.time.Month.FEBRUARY;
        if (m.equals("marzo") || m.equals("march")) return java.time.Month.MARCH;
        if (m.equals("abril") || m.equals("april")) return java.time.Month.APRIL;
        if (m.equals("mayo") || m.equals("may")) return java.time.Month.MAY;
        if (m.equals("junio") || m.equals("june")) return java.time.Month.JUNE;
        if (m.equals("julio") || m.equals("july")) return java.time.Month.JULY;
        if (m.equals("agosto") || m.equals("august")) return java.time.Month.AUGUST;
        if (m.equals("septiembre") || m.equals("september")) return java.time.Month.SEPTEMBER;
        if (m.equals("octubre") || m.equals("october")) return java.time.Month.OCTOBER;
        if (m.equals("noviembre") || m.equals("november")) return java.time.Month.NOVEMBER;
        if (m.equals("diciembre") || m.equals("december")) return java.time.Month.DECEMBER;
        return java.time.Month.JANUARY;
    }

    static class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            FontIcon icon = FontIcon.of(FontAwesomeSolid.EYE, 16);
            icon.setIconColor(java.awt.Color.WHITE);
            setIcon(icon);
        }
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText("Ver");
            return this;
        }
    }

    class EditItemEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private JButton editBtn = new JButton("Editar");
        public EditItemEditor() {
            editBtn.addActionListener(e -> {
                int row = itemsTable.getSelectedRow();
                if (row >= 0) {
                    Long itemId = getItemIdAtRow(row);
                    if (itemId != null) {
                        showEditItemDialog(itemId);
                    }
                }
                fireEditingStopped();
            });
        }
        public java.awt.Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            return editBtn;
        }
        public Object getCellEditorValue() { return "Editar"; }
    }

    class DeleteItemEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private JButton deleteBtn = new JButton("Eliminar");
        public DeleteItemEditor() {
            deleteBtn.addActionListener(e -> {
                int row = itemsTable.getSelectedRow();
                if (row >= 0) {
                    Long itemId = getItemIdAtRow(row);
                    if (itemId != null) {
                        GroceryItemDto itemToDelete = groceryListController.getItemsByListId(selectedListId).stream()
                            .filter(i -> i.id().equals(itemId)).findFirst().orElse(null);
                        if (itemToDelete != null) {
                            com.groseries.application.util.ItemOperation op =
                                com.groseries.application.util.ItemOperation.removeItem(
                                    itemId, selectedListId, itemToDelete.productId(),
                                    itemToDelete.productName());
                            undoStack.push(op);
                        }
                        groceryListController.deleteItem(itemId);
                        loadItems();
                        loadLists();
                    }
                }
                fireEditingStopped();
            });
        }
        public java.awt.Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            return deleteBtn;
        }
        public Object getCellEditorValue() { return "Eliminar"; }
    }

    class ButtonEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private JButton button;
        public ButtonEditor(JTable table) {
            button = new JButton("Ver");
            FontIcon icon = FontIcon.of(FontAwesomeSolid.EYE, 16);
            icon.setIconColor(java.awt.Color.WHITE);
            button.setIcon(icon);
            button.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    String name = (String) table.getModel().getValueAt(row, 1);
                    String store = (String) table.getModel().getValueAt(row, 0);
                    Long productId = findProductIdByNameAndStore(name, store);
                    if (productId != null) showPriceHistoryDialog(productId);
                }
                fireEditingStopped();
            });
        }
        @Override
        public java.awt.Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            return button;
        }
        @Override
        public Object getCellEditorValue() { return "Ver"; }
    }

    private JPanel createAIPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.add(new JLabel("Motor de IA Local"));
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(new JLabel("Análisis inteligente offline de tus compras"));
        headerPanel.add(Box.createVerticalStrut(15));

        JTabbedPane aiTabs = new JTabbedPane();

        aiTabs.addTab("Recomendaciones", createIcon(FontAwesomeSolid.LIGHTBULB), createRecommendationsPanel());
        aiTabs.addTab("Pronóstico", createIcon(FontAwesomeSolid.CHART_LINE), createForecastPanel());
        aiTabs.addTab("Búsqueda Semántica", createIcon(FontAwesomeSolid.SEARCH), createSemanticSearchPanel());
        aiTabs.addTab("Anomalías", createIcon(FontAwesomeSolid.EXCLAMATION_TRIANGLE), createAnomaliesPanel());
        aiTabs.addTab("Configuración", createIcon(FontAwesomeSolid.COG), createAIConfigPanel());

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(aiTabs, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRecommendationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("Actualizar Recomendaciones");
        refreshBtn.setIcon(FontIcon.of(FontAwesomeSolid.SYNC, 16));
        refreshBtn.addActionListener(e -> loadRecommendations());
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.NORTH);

        String[] columns = {"Producto", "Categoría", "Confianza", "Tipo", "Razón"};
        recommendationsModel = new javax.swing.table.DefaultTableModel(new Object[0][5], columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        recommendationsTable = new JTable(recommendationsModel);
        recommendationsTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(recommendationsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createForecastPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.add(new JLabel("Pronóstico de Gasto"));
        infoPanel.add(Box.createVerticalStrut(10));
        JButton refreshBtn = new JButton("Actualizar Pronóstico");
        refreshBtn.setIcon(FontIcon.of(FontAwesomeSolid.SYNC, 16));
        refreshBtn.addActionListener(e -> loadForecast());
        infoPanel.add(refreshBtn);
        panel.add(infoPanel, BorderLayout.NORTH);

        String[] columns = {"Mes", "Predicción", "Rango Inferior", "Rango Superior", "Tendencia", "Alerta"};
        forecastModel = new javax.swing.table.DefaultTableModel(new Object[0][6], columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        forecastTable = new JTable(forecastModel);
        forecastTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(forecastTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSemanticSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        semanticSearchField = new JTextField(25);
        semanticSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { performSemanticSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { performSemanticSearch(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { performSemanticSearch(); }
        });
        JButton searchBtn = new JButton("Buscar");
        searchBtn.setIcon(FontIcon.of(FontAwesomeSolid.SEARCH, 16));
        JLabel exampleLabel = new JLabel("Ej: 'algo para desayunar', 'snacks saludables', 'productos de limpieza'");
        exampleLabel.setForeground(Color.GRAY);
        searchPanel.add(new JLabel("Búsqueda:"));
        searchPanel.add(semanticSearchField);
        searchPanel.add(searchBtn);
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(exampleLabel, BorderLayout.CENTER);

        String[] columns = {"Producto", "Categoría", "Relevancia", "Precio", "Tienda"};
        searchResultsModel = new javax.swing.table.DefaultTableModel(new Object[0][5], columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        searchResultsTable = new JTable(searchResultsModel);
        searchResultsTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(searchResultsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> performSemanticSearch());
        semanticSearchField.addActionListener(e -> searchBtn.doClick());

        return panel;
    }

    private void performSemanticSearch() {
        String query = semanticSearchField.getText().trim();
        if (query.isEmpty()) {
            searchResultsModel.setRowCount(0);
            return;
        }
        java.util.List<com.groseries.core.model.SearchResult> results = LocalAIService.getInstance().semanticSearch(query);
        searchResultsModel.setRowCount(0);
        for (com.groseries.core.model.SearchResult result : results) {
            searchResultsModel.addRow(new Object[]{
                result.productName(),
                result.category(),
                String.format("%.1f%%", result.relevanceScore() * 100),
                String.format("$%.2f", result.price()),
                result.storeId()
            });
        }
    }

    private JPanel createAnomaliesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton detectBtn = new JButton("Detectar Anomalías");
        detectBtn.setIcon(FontIcon.of(FontAwesomeSolid.SEARCH_PLUS, 16));
        detectBtn.addActionListener(e -> loadAnomalies());
        btnPanel.add(detectBtn);
        panel.add(btnPanel, BorderLayout.NORTH);

        String[] columns = {"Tipo", "Título", "Descripción", "Severidad"};
        anomaliesModel = new javax.swing.table.DefaultTableModel(new Object[0][4], columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        anomaliesTable = new JTable(anomaliesModel);
        anomaliesTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(anomaliesTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAIConfigPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        JLabel statusLabel = new JLabel("Estado del Motor IA:");
        JLabel statusValue = new JLabel(LocalAIService.getInstance().isAvailable() ? "Activo" : "Inactivo");
        statusValue.setForeground(LocalAIService.getInstance().isAvailable() ? Color.GREEN : Color.RED);
        statusPanel.add(statusLabel);
        statusPanel.add(statusValue);
        panel.add(statusPanel);

        panel.add(Box.createVerticalStrut(20));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.add(new JLabel("Información del Sistema"));
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(new JLabel("- Motor: Embedding + Smile (CPU)"));
        infoPanel.add(new JLabel("- Memoria: < 300 MB"));
        infoPanel.add(new JLabel("- Inicialización: < 2 segundos"));
        infoPanel.add(new JLabel("- Inferencia: < 150 ms"));
        infoPanel.add(Box.createVerticalStrut(20));
        infoPanel.add(new JLabel("Modelos:"));
        infoPanel.add(new JLabel("- Embeddings: TF-IDF local (fallback)"));
        infoPanel.add(new JLabel("- Predicción: Regresión Lineal (OLS/Ridge)"));
        infoPanel.add(new JLabel("- Anomalías: Detección estadística Z-Score"));
        panel.add(infoPanel);

        return panel;
    }

    private void loadRecommendations() {
        try {
            java.util.List<com.groseries.core.model.ProductSuggestion> recommendations =
                LocalAIService.getInstance().recommend(com.groseries.core.model.UserContext.builder().build());

            recommendationsModel.setRowCount(0);
            if (recommendations.isEmpty()) {
                recommendationsModel.addRow(new Object[]{"Sin datos", "Sin datos", "0%", "", "No hay suficientes datos de compra para generar recomendaciones"});
            } else {
                for (com.groseries.core.model.ProductSuggestion suggestion : recommendations) {
                    recommendationsModel.addRow(new Object[]{
                        suggestion.productName(),
                        suggestion.category(),
                        String.format("%.0f%%", suggestion.confidence() * 100),
                        suggestion.type() != null ? suggestion.type().name() : "",
                        suggestion.reason()
                    });
                }
            }
        } catch (Exception e) {
            recommendationsModel.setRowCount(0);
            recommendationsModel.addRow(new Object[]{"Error", "Error", "0%", "", e.getMessage()});
        }
    }

    private void loadForecast() {
        try {
            com.groseries.core.model.BudgetForecast forecast =
                LocalAIService.getInstance().forecast(com.groseries.core.model.UserContext.builder().build());

            forecastModel.setRowCount(0);
            forecastModel.addRow(new Object[]{
                "Proximo mes",
                String.format("$%.2f", forecast.predictedTotal()),
                String.format("$%.2f", forecast.lowerBound()),
                String.format("$%.2f", forecast.upperBound()),
                String.format("%.1f%%", forecast.trendPercent()),
                forecast.alert() != null ? forecast.alert().name() : ""
            });

            if (forecast.categoryBreakdown() != null && !forecast.categoryBreakdown().isEmpty()) {
                for (java.util.Map.Entry<String, com.groseries.core.model.BudgetForecast.CategoryForecast> entry :
                     forecast.categoryBreakdown().entrySet()) {
                    com.groseries.core.model.BudgetForecast.CategoryForecast cat = entry.getValue();
                    forecastModel.addRow(new Object[]{
                        cat.category(),
                        String.format("$%.2f", cat.predicted()),
                        String.format("$%.2f", cat.lowerBound()),
                        String.format("$%.2f", cat.upperBound()),
                        "-",
                        ""
                    });
                }
            }
        } catch (Exception e) {
            forecastModel.setRowCount(0);
            forecastModel.addRow(new Object[]{"Error", "$0.00", "$0.00", "$0.00", "0%", e.getMessage()});
            e.printStackTrace();
        }
    }

    private void loadAnomalies() {
        try {
            java.util.List<com.groseries.core.model.Insight> anomalies =
                LocalAIService.getInstance().detectAnomalies();

            anomaliesModel.setRowCount(0);
            if (anomalies.isEmpty()) {
                anomaliesModel.addRow(new Object[]{"Sin anomalías", "No se detectaron anomalías", "Todo parece normal", "0%"});
            } else {
                for (com.groseries.core.model.Insight insight : anomalies) {
                    anomaliesModel.addRow(new Object[]{
                        insight.type().name(),
                        insight.title(),
                        insight.description(),
                        String.format("%.0f%%", insight.severity() * 100)
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("[DEBUG] Error: " + e.getMessage());
            anomaliesModel.setRowCount(0);
            anomaliesModel.addRow(new Object[]{"Error", e.getMessage(), "", "0%"});
        }
    }

    static class ColorRenderer extends JLabel implements javax.swing.table.TableCellRenderer {
        public ColorRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof String) {
                String hex = (String) value;
                try {
                    setBackground(Color.decode(hex));
                    setText(hex);
                } catch (Exception e) {
                    setBackground(Color.GRAY);
                    setText(value.toString());
                }
            }
            if (isSelected) {
                setForeground(Color.BLACK);
                setBorder(javax.swing.BorderFactory.createLineBorder(Color.WHITE, 2));
            } else {
                setForeground(Color.BLACK);
                setBorder(null);
            }
            return this;
        }
    }
}