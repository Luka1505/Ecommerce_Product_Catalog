package com.ecommerce.main;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.dao.SupplierDAO;
import com.ecommerce.model.Category;
import com.ecommerce.model.Product;
import com.ecommerce.model.Supplier;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class MainFrame extends JFrame {

    private static final String HOME_CARD = "home";
    private static final String CATEGORY_CARD = "categories";
    private static final String SUPPLIER_CARD = "suppliers";
    private static final String ADD_PRODUCT_CARD = "addProduct";
    private static final String VIEW_PRODUCT_CARD = "viewProducts";
    private static final String UPDATE_PRODUCT_CARD = "updateProduct";
    private static final String DELETE_PRODUCT_CARD = "deleteProduct";
    private static final String SEARCH_PRODUCT_CARD = "searchProduct";
    private static final String FILTER_PRODUCT_CARD = "filterProducts";

    private static final Color APP_BACKGROUND = new Color(243, 246, 252);
    private static final Color SIDEBAR_BACKGROUND = new Color(18, 24, 38);
    private static final Color SIDEBAR_HOVER = new Color(31, 41, 60);
    private static final Color SIDEBAR_ACTIVE = new Color(53, 79, 212);
    private static final Color SURFACE = new Color(255, 255, 255);
    private static final Color SURFACE_MUTED = new Color(247, 249, 252);
    private static final Color BORDER = new Color(226, 232, 240);
    private static final Color TEXT_PRIMARY = new Color(23, 37, 61);
    private static final Color TEXT_SECONDARY = new Color(96, 112, 135);
    private static final Color ACCENT = new Color(81, 106, 245);
    private static final Color ACCENT_SOFT = new Color(234, 239, 255);
    private static final Color SUCCESS = new Color(25, 135, 84);
    private static final Color DANGER = new Color(214, 74, 85);
    private static final Color WARNING = new Color(217, 119, 6);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);

    private final ProductDAO productDAO = new ProductDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, SidebarButton> navigationButtons = new LinkedHashMap<String, SidebarButton>();
    private final Map<String, TopNavButton> topNavigationButtons = new LinkedHashMap<String, TopNavButton>();
    private final Map<String, PageMeta> pageMeta = new LinkedHashMap<String, PageMeta>();

    private final JLabel headerTitleLabel = new JLabel();
    private final JLabel headerSubtitleLabel = new JLabel();
    private final JTextField globalSearchField = new JTextField(20);

    private final JLabel totalProductsValue = createStatValueLabel();
    private final JLabel totalCategoriesValue = createStatValueLabel();
    private final JLabel totalSuppliersValue = createStatValueLabel();
    private final JLabel availableProductsValue = createStatValueLabel();
    public MainFrame() {
        registerPages();

        setTitle("Product Catalog Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1400, 780));
        setSize(1600, 860);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(APP_BACKGROUND);
        rootPanel.add(buildTopNavigation(), BorderLayout.NORTH);
        rootPanel.add(buildMainArea(), BorderLayout.CENTER);

        setContentPane(rootPanel);
        showCard(HOME_CARD);
    }

    private void registerPages() {
        pageMeta.put(HOME_CARD, new PageMeta("Dashboard",
                "Monitor your catalog, jump into product workflows, and keep stock insights close at hand."));
        pageMeta.put(CATEGORY_CARD, new PageMeta("Manage Categories",
                "Browse product categories from the existing backend and use them as references across the app."));
        pageMeta.put(SUPPLIER_CARD, new PageMeta("Manage Suppliers",
                "Create, review, update, delete, and search suppliers using the current SupplierDAO methods."));
        pageMeta.put(ADD_PRODUCT_CARD, new PageMeta("Add Product",
                "Capture product details and send them directly to the existing insert flow in your backend."));
        pageMeta.put(VIEW_PRODUCT_CARD, new PageMeta("View Products",
                "Review products from normal queries, joined details, available-products view, and stored procedures."));
        pageMeta.put(UPDATE_PRODUCT_CARD, new PageMeta("Update Product",
                "Load an existing product, edit its fields, and push updates through the current ProductDAO logic."));
        pageMeta.put(DELETE_PRODUCT_CARD, new PageMeta("Delete Product",
                "Remove a product safely after confirmation by calling the existing delete method."));
        pageMeta.put(SEARCH_PRODUCT_CARD, new PageMeta("Search Product",
                "Find products by name and inspect results in a cleaner table-driven workspace."));
        pageMeta.put(FILTER_PRODUCT_CARD, new PageMeta("Filter Products",
                "Filter products by category, price range, or rating with the backend methods you already built."));
    }

    private JPanel buildTopNavigation() {
        RoundedPanel navigationShell = new RoundedPanel(0, SIDEBAR_BACKGROUND, 0.0f);
        navigationShell.setLayout(new BorderLayout(20, 0));
        navigationShell.setBackground(SIDEBAR_BACKGROUND);
        navigationShell.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JLabel brandBadge = new JLabel("PC", SwingConstants.CENTER);
        brandBadge.setOpaque(true);
        brandBadge.setBackground(ACCENT);
        brandBadge.setForeground(Color.WHITE);
        brandBadge.setFont(new Font("Segoe UI", Font.BOLD, 17));
        brandBadge.setPreferredSize(new Dimension(42, 42));
        brandBadge.setBorder(new LineBorder(ACCENT, 1, true));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel brandTitle = new JLabel("Product Catalog");
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel brandSubtitle = new JLabel("Management System");
        brandSubtitle.setForeground(new Color(176, 186, 204));
        brandSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        brandText.add(brandTitle);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(brandSubtitle);

        brandPanel.add(brandBadge);
        brandPanel.add(brandText);

        JPanel navRow = new JPanel(new GridLayout(1, 9, 6, 0));
        navRow.setOpaque(false);
        navRow.add(createTopNavButton("Dashboard", HOME_CARD));
        navRow.add(createTopNavButton("Categories", CATEGORY_CARD));
        navRow.add(createTopNavButton("Suppliers", SUPPLIER_CARD));
        navRow.add(createTopNavButton("Add Product", ADD_PRODUCT_CARD));
        navRow.add(createTopNavButton("View Products", VIEW_PRODUCT_CARD));
        navRow.add(createTopNavButton("Update Product", UPDATE_PRODUCT_CARD));
        navRow.add(createTopNavButton("Delete Product", DELETE_PRODUCT_CARD));
        navRow.add(createTopNavButton("Search Product", SEARCH_PRODUCT_CARD));
        navRow.add(createTopNavButton("Filter Products", FILTER_PRODUCT_CARD));

        navigationShell.add(brandPanel, BorderLayout.WEST);
        navigationShell.add(navRow, BorderLayout.CENTER);
        return navigationShell;
    }

    private JPanel buildMainArea() {
        JPanel mainArea = new JPanel(new BorderLayout(0, 18));
        mainArea.setBackground(APP_BACKGROUND);
        mainArea.setBorder(new EmptyBorder(20, 22, 20, 22));

        mainArea.add(buildHeader(), BorderLayout.NORTH);

        contentPanel.setOpaque(false);
        contentPanel.add(createPageScrollPane(buildDashboardPanel()), HOME_CARD);
        contentPanel.add(createPageScrollPane(buildCategoryPanel()), CATEGORY_CARD);
        contentPanel.add(createPageScrollPane(buildSupplierPanel()), SUPPLIER_CARD);
        contentPanel.add(createPageScrollPane(buildAddProductPanel()), ADD_PRODUCT_CARD);
        contentPanel.add(createPageScrollPane(buildViewProductsPanel()), VIEW_PRODUCT_CARD);
        contentPanel.add(createPageScrollPane(buildUpdateProductPanel()), UPDATE_PRODUCT_CARD);
        contentPanel.add(createPageScrollPane(buildDeleteProductPanel()), DELETE_PRODUCT_CARD);
        contentPanel.add(createPageScrollPane(buildSearchProductPanel()), SEARCH_PRODUCT_CARD);
        contentPanel.add(createPageScrollPane(buildFilterProductsPanel()), FILTER_PRODUCT_CARD);

        mainArea.add(contentPanel, BorderLayout.CENTER);
        return mainArea;
    }

    private JPanel buildHeader() {
        RoundedPanel header = new RoundedPanel(28, SURFACE, 0.13f);
        header.setLayout(new BorderLayout(18, 0));
        header.setBackground(SURFACE);
        header.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("PRODUCT OPERATIONS HUB");
        eyebrow.setFont(FONT_SMALL_BOLD);
        eyebrow.setForeground(ACCENT);

        headerTitleLabel.setFont(FONT_TITLE);
        headerTitleLabel.setForeground(TEXT_PRIMARY);

        headerSubtitleLabel.setFont(FONT_SUBTITLE);
        headerSubtitleLabel.setForeground(TEXT_SECONDARY);

        left.add(eyebrow);
        left.add(Box.createVerticalStrut(8));
        left.add(headerTitleLabel);
        left.add(Box.createVerticalStrut(6));
        left.add(headerSubtitleLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        styleTextField(globalSearchField);
        globalSearchField.setPreferredSize(new Dimension(260, 42));
        globalSearchField.setToolTipText("Search a page name, for example View Products or Manage Suppliers");
        globalSearchField.addActionListener(event -> searchAndOpenPage());

        ActionButton searchButton = createActionButton("Go", ACCENT, Color.WHITE);
        searchButton.addActionListener(event -> searchAndOpenPage());

        ActionButton refreshButton = createGhostButton("Refresh Stats");
        refreshButton.addActionListener(event -> refreshDashboardStats());

        right.add(globalSearchField);
        right.add(searchButton);
        right.add(refreshButton);

        header.add(left, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildDashboardPanel() {
        JPanel page = createPageContainer();

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 18, 18));
        statsGrid.setOpaque(false);
        statsGrid.add(createStatCard("Total Products", "Catalog entries currently available", totalProductsValue, ACCENT));
        statsGrid.add(createStatCard("Categories", "Distinct category references", totalCategoriesValue, SUCCESS));
        statsGrid.add(createStatCard("Suppliers", "Vendors connected to the catalog", totalSuppliersValue, WARNING));
        statsGrid.add(createStatCard("Available", "Products in stock from the SQL view", availableProductsValue, DANGER));

        JPanel featuresGrid = new JPanel(new GridLayout(0, 3, 18, 18));
        featuresGrid.setOpaque(false);
        featuresGrid.add(createFeatureCard("CT", "Manage Categories",
                "Browse category data and use it as a quick reference for product operations.", CATEGORY_CARD, new Color(82, 103, 242)));
        featuresGrid.add(createFeatureCard("SU", "Manage Suppliers",
                "Create, update, remove, and search supplier records from one place.", SUPPLIER_CARD, new Color(13, 148, 136)));
        featuresGrid.add(createFeatureCard("AP", "Add Product",
                "Capture new catalog entries with rating, stock, category, and supplier details.", ADD_PRODUCT_CARD, new Color(234, 88, 12)));
        featuresGrid.add(createFeatureCard("VW", "View Products",
                "Open product tables, available-product view, joined details, and category procedure results.", VIEW_PRODUCT_CARD, new Color(37, 99, 235)));
        featuresGrid.add(createFeatureCard("UP", "Update Product",
                "Load an existing product and adjust values without touching backend logic.", UPDATE_PRODUCT_CARD, new Color(139, 92, 246)));
        featuresGrid.add(createFeatureCard("DL", "Delete Product",
                "Confirm a record before deletion through the existing DAO method.", DELETE_PRODUCT_CARD, new Color(220, 38, 38)));
        featuresGrid.add(createFeatureCard("SR", "Search Product",
                "Search by product name and inspect matches in a clean result table.", SEARCH_PRODUCT_CARD, new Color(6, 182, 212)));
        featuresGrid.add(createFeatureCard("FL", "Filter Products",
                "Use category, price-range, and rating filters to narrow the catalog quickly.", FILTER_PRODUCT_CARD, new Color(16, 185, 129)));
        featuresGrid.add(createFeatureCard("SQL", "Advanced SQL Features",
                "Access joins, views, and stored procedures through the product screens.", VIEW_PRODUCT_CARD, new Color(99, 102, 241)));

        RoundedPanel overview = new RoundedPanel(24, SURFACE, 0.12f);
        overview.setLayout(new BorderLayout(20, 16));
        overview.setBackground(SURFACE);
        overview.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel overviewText = new JPanel();
        overviewText.setOpaque(false);
        overviewText.setLayout(new BoxLayout(overviewText, BoxLayout.Y_AXIS));

        JLabel overviewTitle = new JLabel("Catalog Overview");
        overviewTitle.setFont(FONT_SECTION);
        overviewTitle.setForeground(TEXT_PRIMARY);

        JLabel overviewBody = new JLabel("<html><div style='width:660px;'>"
                + "This dashboard keeps every major workflow within reach while still using your existing ProductDAO and SupplierDAO methods. "
                + "The UI is only a presentation layer, so your SQL joins, filters, view, and stored procedure integrations stay exactly where they already belong."
                + "</div></html>");
        overviewBody.setFont(FONT_BODY);
        overviewBody.setForeground(TEXT_SECONDARY);

        ActionButton jumpButton = createActionButton("Open View Products", ACCENT, Color.WHITE);
        jumpButton.addActionListener(event -> showCard(VIEW_PRODUCT_CARD));

        ActionButton supplierButton = createGhostButton("Manage Suppliers");
        supplierButton.addActionListener(event -> showCard(SUPPLIER_CARD));

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickActions.setOpaque(false);
        quickActions.add(jumpButton);
        quickActions.add(supplierButton);

        overviewText.add(overviewTitle);
        overviewText.add(Box.createVerticalStrut(8));
        overviewText.add(overviewBody);
        overviewText.add(Box.createVerticalStrut(16));
        overviewText.add(quickActions);

        JLabel badge = new JLabel("LIVE BACKEND");
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setBackground(ACCENT_SOFT);
        badge.setForeground(ACCENT);
        badge.setFont(FONT_SMALL_BOLD);
        badge.setBorder(new EmptyBorder(10, 16, 10, 16));
        badge.setPreferredSize(new Dimension(150, 48));

        overview.add(overviewText, BorderLayout.CENTER);
        overview.add(badge, BorderLayout.EAST);

        page.add(statsGrid);
        page.add(Box.createVerticalStrut(18));
        page.add(overview);
        page.add(Box.createVerticalStrut(18));
        page.add(featuresGrid);

        refreshDashboardStats();
        return page;
    }

    private JPanel buildCategoryPanel() {
        JPanel page = createPageContainer();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_SMALL_BOLD);
        tabs.setBackground(SURFACE_MUTED);
        tabs.addTab("View Categories", buildCategoryViewTab());
        tabs.addTab("Add Category", buildCategoryAddTab());
        tabs.addTab("Update Category", buildCategoryUpdateTab());
        tabs.addTab("Delete Category", buildCategoryDeleteTab());
        tabs.addTab("Search Category", buildCategorySearchTab());

        page.add(createSectionCard("Category Workspace",
                "Manage category records directly so product creation and filtering stay up to date.",
                tabs, null));
        return page;
    }

    private JPanel buildCategoryViewTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        DefaultTableModel categoryModel = createReadOnlyModel("Category ID", "Category Name");
        JTable categoryTable = createStyledTable(categoryModel);

        ActionButton refreshButton = createActionButton("Load Categories", ACCENT, Color.WHITE);
        refreshButton.addActionListener(event -> loadCategories(categoryModel));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        top.setOpaque(false);
        top.add(refreshButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(createTableScrollPane(categoryTable), BorderLayout.CENTER);

        loadCategories(categoryModel);
        return panel;
    }

    private JPanel buildCategoryAddTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JTextField categoryNameField = new JTextField(20);
        styleTextField(categoryNameField);

        ActionButton addButton = createActionButton("Add Category", ACCENT, Color.WHITE);
        addButton.addActionListener(event -> {
            String categoryName = categoryNameField.getText().trim();
            if (categoryName.isEmpty()) {
                showError("Please enter a category name.");
                return;
            }

            boolean success = productDAO.addCategory(new Category(categoryName));
            if (success) {
                showInfo("Category added successfully.");
                categoryNameField.setText("");
                refreshDashboardStats();
            } else {
                showError("Failed to add category. Check for duplicate or invalid values.");
            }
        });

        panel.add(buildFormPanel(
                new String[] { "Category Name" },
                new JTextField[] { categoryNameField },
                addButton), BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildCategoryUpdateTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JTextField categoryIdField = new JTextField(10);
        JTextField categoryNameField = new JTextField(20);
        styleTextField(categoryIdField);
        styleTextField(categoryNameField);

        ActionButton loadButton = createGhostButton("Load Category");
        loadButton.addActionListener(event -> {
            Integer categoryId = parseInteger(categoryIdField.getText(), "Category ID");
            if (categoryId == null) {
                return;
            }

            Category category = productDAO.getCategoryById(categoryId);
            if (category == null) {
                showError("Category not found.");
                return;
            }

            categoryNameField.setText(category.getCategoryName());
        });

        ActionButton updateButton = createActionButton("Update Category", ACCENT, Color.WHITE);
        updateButton.addActionListener(event -> {
            Integer categoryId = parseInteger(categoryIdField.getText(), "Category ID");
            if (categoryId == null) {
                return;
            }

            String categoryName = categoryNameField.getText().trim();
            if (categoryName.isEmpty()) {
                showError("Please enter a category name before updating.");
                return;
            }

            boolean success = productDAO.updateCategory(new Category(categoryId, categoryName));
            if (success) {
                showInfo("Category updated successfully.");
                refreshDashboardStats();
            } else {
                showError("Failed to update category.");
            }
        });

        panel.add(buildEditableForm(
                new String[] { "Category ID", "Category Name" },
                new JTextField[] { categoryIdField, categoryNameField },
                loadButton,
                updateButton,
                0), BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildCategoryDeleteTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JTextField categoryIdField = new JTextField(10);
        styleTextField(categoryIdField);

        ActionButton deleteButton = createActionButton("Delete Category", DANGER, Color.WHITE);
        deleteButton.addActionListener(event -> {
            Integer categoryId = parseInteger(categoryIdField.getText(), "Category ID");
            if (categoryId == null) {
                return;
            }

            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete category with ID " + categoryId + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            boolean success = productDAO.deleteCategory(categoryId);
            if (success) {
                showInfo("Category deleted successfully.");
                categoryIdField.setText("");
                refreshDashboardStats();
            } else {
                showError("Category could not be deleted. It may not exist or may still be used by products.");
            }
        });

        panel.add(buildFormPanel(
                new String[] { "Category ID" },
                new JTextField[] { categoryIdField },
                deleteButton), BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildCategorySearchTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        JTextField searchField = new JTextField(18);
        styleTextField(searchField);
        ActionButton searchButton = createActionButton("Search Category", ACCENT, Color.WHITE);

        DefaultTableModel categoryModel = createReadOnlyModel("Category ID", "Category Name");
        JTable categoryTable = createStyledTable(categoryModel);

        searchButton.addActionListener(event -> {
            String categoryName = searchField.getText().trim();
            if (categoryName.isEmpty()) {
                showError("Please enter a category name to search.");
                return;
            }

            populateCategoryTable(categoryModel, productDAO.searchCategoryByName(categoryName));
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        top.setOpaque(false);
        top.add(createFieldLabel("Category Name"));
        top.add(searchField);
        top.add(searchButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(createTableScrollPane(categoryTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSupplierPanel() {
        JPanel page = createPageContainer();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_SMALL_BOLD);
        tabs.setBackground(SURFACE_MUTED);
        tabs.addTab("View Suppliers", buildSupplierViewTab());
        tabs.addTab("Add Supplier", buildSupplierAddTab());
        tabs.addTab("Update Supplier", buildSupplierUpdateTab());
        tabs.addTab("Delete Supplier", buildSupplierDeleteTab());
        tabs.addTab("Search Supplier", buildSupplierSearchTab());

        page.add(createSectionCard("Supplier Workspace",
                "Every tab here is connected directly to your existing SupplierDAO operations.", tabs, null));
        return page;
    }

    private JPanel buildSupplierViewTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        DefaultTableModel supplierModel = createReadOnlyModel("Supplier ID", "Supplier Name", "Contact Email");
        JTable supplierTable = createStyledTable(supplierModel);

        ActionButton refreshButton = createActionButton("Load Suppliers", ACCENT, Color.WHITE);
        refreshButton.addActionListener(event -> loadSuppliers(supplierModel));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        top.setOpaque(false);
        top.add(refreshButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(createTableScrollPane(supplierTable), BorderLayout.CENTER);

        loadSuppliers(supplierModel);
        return panel;
    }

    private JPanel buildSupplierAddTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JTextField supplierNameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        styleTextField(supplierNameField);
        styleTextField(emailField);

        ActionButton addButton = createActionButton("Add Supplier", ACCENT, Color.WHITE);
        addButton.addActionListener(event -> {
            String name = supplierNameField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                showError("Please enter both supplier name and contact email.");
                return;
            }

            Supplier supplier = new Supplier(name, email);
            boolean success = supplierDAO.addSupplier(supplier);

            if (success) {
                showInfo("Supplier added successfully.");
                supplierNameField.setText("");
                emailField.setText("");
                refreshDashboardStats();
            } else {
                showError("Failed to add supplier. Check the database connection and values.");
            }
        });

        panel.add(buildFormPanel(
                new String[] { "Supplier Name", "Contact Email" },
                new JTextField[] { supplierNameField, emailField },
                addButton), BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildSupplierUpdateTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JTextField supplierIdField = new JTextField(10);
        JTextField supplierNameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        styleTextField(supplierIdField);
        styleTextField(supplierNameField);
        styleTextField(emailField);

        ActionButton loadButton = createGhostButton("Load Supplier");
        loadButton.addActionListener(event -> {
            Integer supplierId = parseInteger(supplierIdField.getText(), "Supplier ID");
            if (supplierId == null) {
                return;
            }

            Supplier supplier = supplierDAO.getSupplierById(supplierId);
            if (supplier == null) {
                showError("Supplier not found.");
                return;
            }

            supplierNameField.setText(supplier.getSupplierName());
            emailField.setText(supplier.getContactEmail());
        });

        ActionButton updateButton = createActionButton("Update Supplier", ACCENT, Color.WHITE);
        updateButton.addActionListener(event -> {
            Integer supplierId = parseInteger(supplierIdField.getText(), "Supplier ID");
            if (supplierId == null) {
                return;
            }

            String name = supplierNameField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                showError("Please load or enter supplier details before updating.");
                return;
            }

            Supplier supplier = new Supplier(supplierId, name, email);
            boolean success = supplierDAO.updateSupplier(supplier);

            if (success) {
                showInfo("Supplier updated successfully.");
                refreshDashboardStats();
            } else {
                showError("Failed to update supplier.");
            }
        });

        JPanel form = buildEditableForm(
                new String[] { "Supplier ID", "Supplier Name", "Contact Email" },
                new JTextField[] { supplierIdField, supplierNameField, emailField },
                loadButton,
                updateButton,
                0);

        panel.add(form, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildSupplierDeleteTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JTextField supplierIdField = new JTextField(10);
        styleTextField(supplierIdField);

        ActionButton deleteButton = createActionButton("Delete Supplier", DANGER, Color.WHITE);
        deleteButton.addActionListener(event -> {
            Integer supplierId = parseInteger(supplierIdField.getText(), "Supplier ID");
            if (supplierId == null) {
                return;
            }

            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete supplier with ID " + supplierId + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            boolean success = supplierDAO.deleteSupplier(supplierId);
            if (success) {
                showInfo("Supplier deleted successfully.");
                supplierIdField.setText("");
                refreshDashboardStats();
            } else {
                showError("Supplier not found or could not be deleted.");
            }
        });

        panel.add(buildFormPanel(
                new String[] { "Supplier ID" },
                new JTextField[] { supplierIdField },
                deleteButton), BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildSupplierSearchTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        JTextField searchField = new JTextField(18);
        styleTextField(searchField);
        ActionButton searchButton = createActionButton("Search Supplier", ACCENT, Color.WHITE);

        DefaultTableModel supplierModel = createReadOnlyModel("Supplier ID", "Supplier Name", "Contact Email");
        JTable supplierTable = createStyledTable(supplierModel);

        searchButton.addActionListener(event -> {
            String supplierName = searchField.getText().trim();
            if (supplierName.isEmpty()) {
                showError("Please enter a supplier name to search.");
                return;
            }

            List<Supplier> suppliers = supplierDAO.searchSupplierByName(supplierName);
            populateSupplierTable(supplierModel, suppliers);
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        top.setOpaque(false);
        top.add(createFieldLabel("Supplier Name"));
        top.add(searchField);
        top.add(searchButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(createTableScrollPane(supplierTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAddProductPanel() {
        JPanel page = createPageContainer();

        JTextField nameField = new JTextField(20);
        JTextField priceField = new JTextField(20);
        JTextField ratingField = new JTextField(20);
        JTextField stockField = new JTextField(20);
        JTextField categoryIdField = new JTextField(20);
        JTextField supplierIdField = new JTextField(20);
        styleTextField(nameField);
        styleTextField(priceField);
        styleTextField(ratingField);
        styleTextField(stockField);
        styleTextField(categoryIdField);
        styleTextField(supplierIdField);

        ActionButton submitButton = createActionButton("Submit Product", ACCENT, Color.WHITE);
        submitButton.addActionListener(event -> {
            String name = nameField.getText().trim();
            Double price = parseDouble(priceField.getText(), "Price");
            Double rating = parseDouble(ratingField.getText(), "Rating");
            Integer stock = parseInteger(stockField.getText(), "Stock");
            Integer categoryId = parseInteger(categoryIdField.getText(), "Category ID");
            Integer supplierId = parseInteger(supplierIdField.getText(), "Supplier ID");

            if (name.isEmpty() || price == null || rating == null || stock == null
                    || categoryId == null || supplierId == null) {
                if (name.isEmpty()) {
                    showError("Product Name cannot be empty.");
                }
                return;
            }

            Product product = new Product(name, price, rating, stock, categoryId, supplierId);
            boolean success = productDAO.addProduct(product);

            if (success) {
                showInfo("Product added successfully.");
                clearFields(nameField, priceField, ratingField, stockField, categoryIdField, supplierIdField);
                refreshDashboardStats();
            } else {
                showError("Failed to add product. Check the entered values and database setup.");
            }
        });

        page.add(createSectionCard("Product Details",
                "Enter the exact values expected by your existing insertProduct flow.",
                buildFormPanel(
                        new String[] { "Product Name", "Price", "Rating", "Stock", "Category ID", "Supplier ID" },
                        new JTextField[] { nameField, priceField, ratingField, stockField, categoryIdField, supplierIdField },
                        submitButton), null));
        page.add(Box.createVerticalStrut(18));
        page.add(createSectionCard("Reference Data",
                "Use these tables as quick lookups while filling category and supplier IDs.",
                buildReferencePanel(), null));
        return page;
    }

    private JPanel buildViewProductsPanel() {
        JPanel page = createPageContainer();

        DefaultTableModel productModel = createReadOnlyModel(
                "ID", "Name", "Price", "Rating", "Stock", "Category", "Supplier");
        JTable productTable = createStyledTable(productModel);

        ActionButton loadAllButton = createActionButton("Load All Products", ACCENT, Color.WHITE);
        loadAllButton.addActionListener(event -> populateProductTable(productModel, productDAO.getAllProducts()));

        ActionButton loadDetailedButton = createGhostButton("Load With Details");
        loadDetailedButton.addActionListener(event -> populateProductTable(
                productModel, productDAO.getProductsWithCategoryAndSupplier()));

        ActionButton availableButton = createGhostButton("Show Available Products");
        availableButton.addActionListener(event -> populateProductTable(productModel, productDAO.getAvailableProducts()));

        JTextField categoryIdField = new JTextField(10);
        styleTextField(categoryIdField);

        ActionButton procedureButton = createGhostButton("Products by Category");
        procedureButton.addActionListener(event -> {
            Integer categoryId = parseInteger(categoryIdField.getText(), "Category ID");
            if (categoryId == null) {
                return;
            }
            populateProductTable(productModel, productDAO.callStoredProcedure(categoryId));
        });

        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        controlBar.setOpaque(false);
        controlBar.add(loadAllButton);
        controlBar.add(loadDetailedButton);
        controlBar.add(availableButton);
        controlBar.add(createFieldLabel("Category ID"));
        controlBar.add(categoryIdField);
        controlBar.add(procedureButton);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(controlBar, BorderLayout.NORTH);
        body.add(createTableScrollPane(productTable), BorderLayout.CENTER);

        page.add(createSectionCard("Product Results",
                "Switch between standard listings, joined results, SQL views, and stored-procedure responses.",
                body, null));

        populateProductTable(productModel, productDAO.getAllProducts());
        return page;
    }

    private JPanel buildUpdateProductPanel() {
        JPanel page = createPageContainer();

        JTextField productIdField = new JTextField(12);
        JTextField nameField = new JTextField(20);
        JTextField priceField = new JTextField(20);
        JTextField ratingField = new JTextField(20);
        JTextField stockField = new JTextField(20);
        JTextField categoryIdField = new JTextField(20);
        JTextField supplierIdField = new JTextField(20);
        styleTextField(productIdField);
        styleTextField(nameField);
        styleTextField(priceField);
        styleTextField(ratingField);
        styleTextField(stockField);
        styleTextField(categoryIdField);
        styleTextField(supplierIdField);

        ActionButton loadButton = createGhostButton("Load Product");
        loadButton.addActionListener(event -> {
            Integer productId = parseInteger(productIdField.getText(), "Product ID");
            if (productId == null) {
                return;
            }

            Product product = productDAO.getProductById(productId);
            if (product == null) {
                showError("Product not found.");
                return;
            }

            nameField.setText(product.getProductName());
            priceField.setText(String.valueOf(product.getPrice()));
            ratingField.setText(String.valueOf(product.getRating()));
            stockField.setText(String.valueOf(product.getStock()));
            categoryIdField.setText(String.valueOf(product.getCategoryId()));
            supplierIdField.setText(String.valueOf(product.getSupplierId()));
        });

        ActionButton updateButton = createActionButton("Update Product", ACCENT, Color.WHITE);
        updateButton.addActionListener(event -> {
            Integer productId = parseInteger(productIdField.getText(), "Product ID");
            Double price = parseDouble(priceField.getText(), "Price");
            Double rating = parseDouble(ratingField.getText(), "Rating");
            Integer stock = parseInteger(stockField.getText(), "Stock");
            Integer categoryId = parseInteger(categoryIdField.getText(), "Category ID");
            Integer supplierId = parseInteger(supplierIdField.getText(), "Supplier ID");

            String name = nameField.getText().trim();
            if (productId == null || name.isEmpty() || price == null || rating == null
                    || stock == null || categoryId == null || supplierId == null) {
                if (name.isEmpty()) {
                    showError("Product Name cannot be empty.");
                }
                return;
            }

            Product updatedProduct = new Product(productId, name, price, rating, stock, categoryId, supplierId);
            boolean success = productDAO.updateProduct(updatedProduct);

            if (success) {
                showInfo("Product updated successfully.");
                refreshDashboardStats();
            } else {
                showError("Failed to update product.");
            }
        });

        page.add(createSectionCard("Edit Product",
                "Load a product first, then update the exact fields already supported by ProductDAO.updateProduct().",
                buildEditableForm(
                        new String[] { "Product ID", "Product Name", "Price", "Rating", "Stock", "Category ID", "Supplier ID" },
                        new JTextField[] { productIdField, nameField, priceField, ratingField, stockField, categoryIdField, supplierIdField },
                        loadButton,
                        updateButton,
                        0), null));
        page.add(Box.createVerticalStrut(18));
        page.add(createSectionCard("Reference Data",
                "Keep category and supplier IDs visible while adjusting existing products.",
                buildReferencePanel(), null));
        return page;
    }

    private JPanel buildDeleteProductPanel() {
        JPanel page = createPageContainer();

        JTextField productIdField = new JTextField(15);
        styleTextField(productIdField);

        ActionButton deleteButton = createActionButton("Delete Product", DANGER, Color.WHITE);
        deleteButton.addActionListener(event -> {
            Integer productId = parseInteger(productIdField.getText(), "Product ID");
            if (productId == null) {
                return;
            }

            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete product with ID " + productId + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            boolean success = productDAO.deleteProduct(productId);
            if (success) {
                showInfo("Product deleted successfully.");
                productIdField.setText("");
                refreshDashboardStats();
            } else {
                showError("Product not found or could not be deleted.");
            }
        });

        page.add(createSectionCard("Delete Product",
                "Use the product ID to remove a record after confirmation.",
                buildFormPanel(new String[] { "Product ID" }, new JTextField[] { productIdField }, deleteButton), null));
        return page;
    }

    private JPanel buildSearchProductPanel() {
        JPanel page = createPageContainer();

        JTextField productNameField = new JTextField(18);
        styleTextField(productNameField);
        ActionButton searchButton = createActionButton("Search", ACCENT, Color.WHITE);

        DefaultTableModel productModel = createReadOnlyModel(
                "ID", "Name", "Price", "Rating", "Stock", "Category", "Supplier");
        JTable productTable = createStyledTable(productModel);

        searchButton.addActionListener(event -> {
            String productName = productNameField.getText().trim();
            if (productName.isEmpty()) {
                showError("Please enter a product name.");
                return;
            }

            List<Product> products = productDAO.searchProductByName(productName);
            populateProductTable(productModel, products);
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        top.setOpaque(false);
        top.add(createFieldLabel("Product Name"));
        top.add(productNameField);
        top.add(searchButton);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(top, BorderLayout.NORTH);
        body.add(createTableScrollPane(productTable), BorderLayout.CENTER);

        page.add(createSectionCard("Search Results",
                "Search products by name using the existing ProductDAO.searchProductByName() method.",
                body, null));
        return page;
    }

    private JPanel buildFilterProductsPanel() {
        JPanel page = createPageContainer();

        DefaultTableModel productModel = createReadOnlyModel(
                "ID", "Name", "Price", "Rating", "Stock", "Category", "Supplier");
        JTable productTable = createStyledTable(productModel);

        JTextField categoryIdField = new JTextField(8);
        JTextField minPriceField = new JTextField(8);
        JTextField maxPriceField = new JTextField(8);
        JTextField ratingField = new JTextField(8);
        styleTextField(categoryIdField);
        styleTextField(minPriceField);
        styleTextField(maxPriceField);
        styleTextField(ratingField);

        ActionButton categoryButton = createActionButton("Apply Category Filter", ACCENT, Color.WHITE);
        categoryButton.addActionListener(event -> {
            Integer categoryId = parseInteger(categoryIdField.getText(), "Category ID");
            if (categoryId == null) {
                return;
            }
            populateProductTable(productModel, productDAO.searchByCategory(categoryId));
        });

        ActionButton priceButton = createGhostButton("Apply Price Range");
        priceButton.addActionListener(event -> {
            Double minPrice = parseDouble(minPriceField.getText(), "Minimum Price");
            Double maxPrice = parseDouble(maxPriceField.getText(), "Maximum Price");
            if (minPrice == null || maxPrice == null) {
                return;
            }
            populateProductTable(productModel, productDAO.searchByPriceRange(minPrice, maxPrice));
        });

        ActionButton ratingButton = createGhostButton("Apply Rating Filter");
        ratingButton.addActionListener(event -> {
            Double rating = parseDouble(ratingField.getText(), "Rating");
            if (rating == null) {
                return;
            }
            populateProductTable(productModel, productDAO.searchByRating(rating));
        });

        JPanel filters = new JPanel(new GridLayout(0, 1, 14, 14));
        filters.setOpaque(false);
        filters.add(buildInlineFilterPanel(
                new String[] { "Category ID" },
                new JTextField[] { categoryIdField },
                categoryButton));
        filters.add(buildInlineFilterPanel(
                new String[] { "Min Price", "Max Price" },
                new JTextField[] { minPriceField, maxPriceField },
                priceButton));
        filters.add(buildInlineFilterPanel(
                new String[] { "Minimum Rating" },
                new JTextField[] { ratingField },
                ratingButton));

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(filters, BorderLayout.NORTH);
        body.add(createTableScrollPane(productTable), BorderLayout.CENTER);

        page.add(createSectionCard("Filter Workspace",
                "Apply category, price-range, or rating filters through the backend methods already available in ProductDAO.",
                body, null));
        return page;
    }

    private JPanel buildReferencePanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 16, 16));
        panel.setOpaque(false);

        DefaultTableModel categoryModel = createReadOnlyModel("Category ID", "Category Name");
        DefaultTableModel supplierModel = createReadOnlyModel("Supplier ID", "Supplier Name", "Email");

        JTable categoryTable = createStyledTable(categoryModel);
        JTable supplierTable = createStyledTable(supplierModel);

        JPanel categorySection = createSectionCard("Available Categories",
                "Quick ID lookup for product forms.",
                createTableScrollPane(categoryTable), null);
        JPanel supplierSection = createSectionCard("Available Suppliers",
                "Quick supplier lookup for product forms.",
                createTableScrollPane(supplierTable), null);

        panel.add(categorySection);
        panel.add(supplierSection);

        loadCategories(categoryModel);
        loadSuppliers(supplierModel);
        return panel;
    }

    private JPanel createPageContainer() {
        JPanel page = new ScrollablePagePanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(4, 4, 12, 4));
        return page;
    }

    private JPanel createSectionCard(String titleText, String descriptionText, Component body, Component trailing) {
        RoundedPanel panel = new RoundedPanel(26, SURFACE, 0.12f);
        panel.setLayout(new BorderLayout(0, 18));
        panel.setBackground(SURFACE);
        panel.setBorder(new EmptyBorder(22, 22, 22, 22));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel(new BorderLayout(16, 0));
        top.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(titleText);
        title.setFont(FONT_SECTION);
        title.setForeground(TEXT_PRIMARY);

        JLabel description = new JLabel("<html><div style='width:680px;'>" + descriptionText + "</div></html>");
        description.setFont(FONT_BODY);
        description.setForeground(TEXT_SECONDARY);

        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(description);

        top.add(heading, BorderLayout.CENTER);

        if (trailing != null) {
            top.add(trailing, BorderLayout.EAST);
        }

        panel.add(top, BorderLayout.NORTH);

        if (body != null) {
            panel.add(body, BorderLayout.CENTER);
        }

        return panel;
    }

    private JPanel buildFormPanel(String[] labels, JTextField[] fields, JButton actionButton) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints gbc = createDefaultGbc();

        for (int index = 0; index < labels.length; index++) {
            addFormRow(panel, gbc, index, labels[index], fields[index]);
        }

        gbc.gridx = 1;
        gbc.gridy = labels.length;
        gbc.insets = new Insets(18, 10, 0, 10);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(actionButton, gbc);

        return panel;
    }

    private JPanel buildEditableForm(String[] labels, JTextField[] fields, JButton loadButton, JButton actionButton,
            int loadButtonRow) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints gbc = createDefaultGbc();
        for (int index = 0; index < labels.length; index++) {
            addFormRow(panel, gbc, index, labels[index], fields[index]);
        }

        gbc.gridx = 2;
        gbc.gridy = loadButtonRow;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(loadButton, gbc);

        gbc.gridx = 1;
        gbc.gridy = labels.length;
        gbc.insets = new Insets(18, 10, 0, 10);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(actionButton, gbc);

        return panel;
    }

    private JPanel buildInlineFilterPanel(String[] labels, JTextField[] fields, JButton actionButton) {
        RoundedPanel panel = new RoundedPanel(22, SURFACE_MUTED, 0.08f);
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));
        panel.setBackground(SURFACE_MUTED);
        panel.setBorder(new EmptyBorder(6, 8, 6, 8));

        for (int index = 0; index < labels.length; index++) {
            panel.add(createFieldLabel(labels[index]));
            fields[index].setPreferredSize(new Dimension(110, 40));
            panel.add(fields[index]);
        }
        panel.add(actionButton);
        return panel;
    }

    private GridBagConstraints createDefaultGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(createFieldLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        field.setPreferredSize(new Dimension(260, 42));
        panel.add(field, gbc);
    }

    private SidebarButton createSidebarButton(String iconText, String label, String cardName) {
        SidebarButton button = new SidebarButton(iconText, label);
        button.addActionListener(event -> showCard(cardName));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        navigationButtons.put(cardName, button);
        return button;
    }

    private TopNavButton createTopNavButton(String label, String cardName) {
        TopNavButton button = new TopNavButton(label);
        button.addActionListener(event -> showCard(cardName));
        topNavigationButtons.put(cardName, button);
        return button;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL_BOLD);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JLabel createMutedLabel(String text) {
        JLabel label = new JLabel("<html><div style='width:760px;'>" + text + "</div></html>");
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    private JLabel createStatValueLabel() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JPanel createStatCard(String title, String caption, JLabel valueLabel, Color accentColor) {
        RoundedPanel card = new RoundedPanel(24, SURFACE, 0.12f);
        card.setLayout(new BorderLayout(12, 12));
        card.setBackground(SURFACE);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel badge = new JLabel(title.substring(0, 1), SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setBackground(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 30));
        badge.setForeground(accentColor);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 18));
        badge.setPreferredSize(new Dimension(42, 42));
        badge.setBorder(new LineBorder(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 40), 1, true));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SMALL_BOLD);
        titleLabel.setForeground(TEXT_SECONDARY);

        JLabel captionLabel = new JLabel("<html><div style='width:180px;'>" + caption + "</div></html>");
        captionLabel.setFont(FONT_SMALL);
        captionLabel.setForeground(TEXT_SECONDARY);

        text.add(titleLabel);
        text.add(Box.createVerticalStrut(8));
        text.add(valueLabel);
        text.add(Box.createVerticalStrut(6));
        text.add(captionLabel);

        card.add(badge, BorderLayout.NORTH);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private FeatureCardButton createFeatureCard(String badge, String title, String description, String cardName,
            Color accentColor) {
        FeatureCardButton card = new FeatureCardButton(badge, title, description, accentColor);
        card.addActionListener(event -> showCard(cardName));
        return card;
    }

    private ActionButton createActionButton(String text, Color background, Color foreground) {
        return new ActionButton(text, background, foreground, 18);
    }

    private ActionButton createGhostButton(String text) {
        return new ActionButton(text, ACCENT_SOFT, ACCENT, 18);
    }

    private void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE_MUTED);
        field.setCaretColor(ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(10, 14, 10, 14)));
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(SURFACE);
        table.setRowHeight(34);
        table.setGridColor(BORDER);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ACCENT_SOFT);
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setBackground(SURFACE_MUTED);
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        return table;
    }

    private JScrollPane createTableScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(SURFACE);
        return scrollPane;
    }

    private JScrollPane createPageScrollPane(JPanel page) {
        JScrollPane scrollPane = new JScrollPane(page);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private DefaultTableModel createReadOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void loadCategories(DefaultTableModel categoryModel) {
        List<Category> categories = productDAO.getAllCategories();
        populateCategoryTable(categoryModel, categories);
    }

    private void populateCategoryTable(DefaultTableModel categoryModel, List<Category> categories) {
        categoryModel.setRowCount(0);
        for (Category category : categories) {
            categoryModel.addRow(new Object[] {
                    category.getCategoryId(),
                    category.getCategoryName()
            });
        }
    }

    private void loadSuppliers(DefaultTableModel supplierModel) {
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        populateSupplierTable(supplierModel, suppliers);
    }

    private void populateSupplierTable(DefaultTableModel supplierModel, List<Supplier> suppliers) {
        supplierModel.setRowCount(0);
        for (Supplier supplier : suppliers) {
            supplierModel.addRow(new Object[] {
                    supplier.getSupplierId(),
                    supplier.getSupplierName(),
                    supplier.getContactEmail()
            });
        }
    }

    private void populateProductTable(DefaultTableModel productModel, List<Product> products) {
        productModel.setRowCount(0);

        for (Product product : products) {
            String categoryValue = product.getCategoryName() != null
                    ? product.getCategoryName()
                    : String.valueOf(product.getCategoryId());
            String supplierValue = product.getSupplierName() != null
                    ? product.getSupplierName()
                    : String.valueOf(product.getSupplierId());

            productModel.addRow(new Object[] {
                    product.getProductId(),
                    product.getProductName(),
                    product.getPrice(),
                    product.getRating(),
                    product.getStock(),
                    categoryValue,
                    supplierValue
            });
        }
    }

    private void refreshDashboardStats() {
        totalProductsValue.setText(String.valueOf(productDAO.getAllProducts().size()));
        totalCategoriesValue.setText(String.valueOf(productDAO.getAllCategories().size()));
        totalSuppliersValue.setText(String.valueOf(supplierDAO.getAllSuppliers().size()));
        availableProductsValue.setText(String.valueOf(productDAO.getAvailableProducts().size()));
    }

    private void searchAndOpenPage() {
        String query = globalSearchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            showError("Enter a page name to open from the header search.");
            return;
        }

        for (Map.Entry<String, PageMeta> entry : pageMeta.entrySet()) {
            String cardName = entry.getKey();
            PageMeta meta = entry.getValue();

            if (meta.title.toLowerCase().contains(query) || meta.subtitle.toLowerCase().contains(query)) {
                showCard(cardName);
                return;
            }
        }

        showError("No matching section was found for \"" + globalSearchField.getText().trim() + "\".");
    }

    private Integer parseInteger(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            showError(fieldName + " must be a valid integer.");
            return null;
        }
    }

    private Double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException exception) {
            showError(fieldName + " must be a valid number.");
            return null;
        }
    }

    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private void showCard(String cardName) {
        PageMeta meta = pageMeta.get(cardName);
        if (meta != null) {
            headerTitleLabel.setText(meta.title);
            headerSubtitleLabel.setText(meta.subtitle);
        }

        for (Map.Entry<String, SidebarButton> entry : navigationButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardName));
        }

        for (Map.Entry<String, TopNavButton> entry : topNavigationButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardName));
        }

        if (HOME_CARD.equals(cardName)) {
            refreshDashboardStats();
        }

        cardLayout.show(contentPanel, cardName);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static final class PageMeta {
        private final String title;
        private final String subtitle;

        private PageMeta(String title, String subtitle) {
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private static final class RoundedPanel extends JPanel {
        private final int radius;
        private final float shadowAlpha;

        private RoundedPanel(int radius, Color background, float shadowAlpha) {
            this.radius = radius;
            this.shadowAlpha = shadowAlpha;
            setOpaque(false);
            setBackground(background);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(18, 24, 38, Math.round(255 * shadowAlpha)));
            g2.fillRoundRect(8, 10, getWidth() - 16, getHeight() - 12, radius, radius);

            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, radius, radius);

            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class ActionButton extends JButton {
        private final Color baseColor;
        private final Color hoverColor;
        private final Color textColor;
        private boolean hovered;
        private final int radius;

        private ActionButton(String text, Color background, Color foreground, int radius) {
            super(text);
            this.baseColor = background;
            this.hoverColor = background.darker();
            this.textColor = foreground;
            this.radius = radius;

            setFont(FONT_SMALL_BOLD);
            setForeground(foreground);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 18, 10, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color paintColor = hovered ? hoverColor : baseColor;
            GradientPaint gradient = new GradientPaint(0, 0, paintColor, getWidth(), getHeight(),
                    paintColor.brighter());
            g2.setPaint(gradient);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

            if (hovered) {
                g2.setColor(new Color(18, 24, 38, 30));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }

            g2.dispose();
            setForeground(textColor);
            super.paintComponent(graphics);
        }
    }

    private static final class SidebarButton extends JButton {
        private final String iconText;
        private final String fullLabel;
        private boolean hovered;
        private boolean active;
        private boolean collapsed;

        private SidebarButton(String iconText, String label) {
            super(label);
            this.iconText = iconText;
            this.fullLabel = label;

            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(new Color(224, 231, 255));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(14, 58, 14, 18));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            });
        }

        private void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        private void setCollapsed(boolean collapsed) {
            this.collapsed = collapsed;
            setText(collapsed ? "" : fullLabel);
            setHorizontalAlignment(collapsed ? SwingConstants.CENTER : SwingConstants.LEFT);
            setBorder(collapsed
                    ? new EmptyBorder(14, 0, 14, 0)
                    : new EmptyBorder(14, 58, 14, 18));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color background = active ? SIDEBAR_ACTIVE : hovered ? SIDEBAR_HOVER : SIDEBAR_BACKGROUND;
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

            g2.setColor(active ? new Color(255, 255, 255, 52) : new Color(255, 255, 255, 24));
            int badgeX = collapsed ? (getWidth() - 30) / 2 : 14;
            g2.fillRoundRect(badgeX, 10, 30, 30, 14, 14);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(active ? Color.WHITE : new Color(220, 227, 241));
            FontMetrics metrics = g2.getFontMetrics();
            int badgeWidth = metrics.stringWidth(iconText);
            int textX = collapsed ? (getWidth() / 2) - (badgeWidth / 2) : 29 - (badgeWidth / 2);
            g2.drawString(iconText, textX, 29);

            if (active && !collapsed) {
                g2.setColor(new Color(255, 255, 255, 180));
                g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            }

            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class FeatureCardButton extends JButton {
        private final String badge;
        private final String title;
        private final String description;
        private final Color accentColor;
        private boolean hovered;

        private FeatureCardButton(String badge, String title, String description, Color accentColor) {
            this.badge = badge;
            this.title = title;
            this.description = description;
            this.accentColor = accentColor;

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(260, 178));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int insetTop = hovered ? 4 : 8;
            int shadowY = hovered ? 12 : 14;
            int cardHeight = getHeight() - shadowY;

            g2.setColor(new Color(15, 23, 42, hovered ? 40 : 24));
            g2.fillRoundRect(8, shadowY, getWidth() - 16, cardHeight - insetTop, 24, 24);

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, insetTop, getWidth() - 8, cardHeight, 24, 24);

            g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), hovered ? 48 : 36));
            g2.fillRoundRect(18, 20, 52, 38, 19, 19);

            g2.setColor(accentColor);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            FontMetrics badgeMetrics = g2.getFontMetrics();
            g2.drawString(badge, 44 - (badgeMetrics.stringWidth(badge) / 2), 44);

            g2.setColor(TEXT_PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
            g2.drawString(title, 18, 88);

            g2.setFont(FONT_BODY);
            g2.setColor(TEXT_SECONDARY);
            drawWrappedText(g2, description, 18, 110, getWidth() - 48, 18, 3);

            g2.setColor(accentColor);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.drawString(">", getWidth() - 34, getHeight() - 28);

            g2.dispose();
        }

        private void drawWrappedText(Graphics2D g2, String text, int x, int y, int maxWidth, int lineHeight, int maxLines) {
            FontMetrics metrics = g2.getFontMetrics();
            String[] words = text.split(" ");
            StringBuilder line = new StringBuilder();
            int currentY = y;
            int lines = 0;

            for (int index = 0; index < words.length; index++) {
                String candidate = line.length() == 0 ? words[index] : line + " " + words[index];
                if (metrics.stringWidth(candidate) > maxWidth) {
                    g2.drawString(line.toString(), x, currentY);
                    currentY += lineHeight;
                    lines++;
                    line = new StringBuilder(words[index]);
                    if (lines == maxLines - 1) {
                        break;
                    }
                } else {
                    line = new StringBuilder(candidate);
                }
            }

            if (lines < maxLines && line.length() > 0) {
                g2.drawString(line.toString(), x, currentY);
            }
        }
    }

    private static final class TopNavButton extends JButton {
        private boolean hovered;
        private boolean active;

        private TopNavButton(String label) {
            super(label);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(new Color(224, 231, 255));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 12, 10, 12));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            });
        }

        private void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color background = active ? ACCENT : hovered ? SIDEBAR_HOVER : new Color(255, 255, 255, 18);
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

            if (active) {
                g2.setColor(new Color(255, 255, 255, 50));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            }

            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class ScrollablePagePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
