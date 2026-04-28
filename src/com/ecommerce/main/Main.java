package com.ecommerce.main;

import com.ecommerce.model.Product;
import com.ecommerce.model.Category;
import com.ecommerce.model.Supplier;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.dao.SupplierDAO;
import java.util.List;
import java.util.Scanner;
import javax.swing.SwingUtilities;

/**
 * Main Application Class - E-commerce Product Catalog System
 * Provides a comprehensive console-based interface for managing products and suppliers in the e-commerce database.
 * Features: CRUD operations, advanced search, JOIN queries, stored procedures, VIEW queries, and supplier management.
 */
public class Main {
    
    private static ProductDAO productDAO = new ProductDAO();
    private static SupplierDAO supplierDAO = new SupplierDAO();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }

    /**
     * Display welcome banner
     */
    private static void displayWelcomeBanner() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║    E-COMMERCE PRODUCT CATALOG MANAGEMENT SYSTEM               ║");
        System.out.println("║    Powered by Java + MySQL with Advanced DBMS Features        ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");
    }

    /**
     * Run main menu loop
     */
    private static void runMainMenu() {
        boolean running = true;

        while (running) {
            displayMainMenu();
            int choice = getUserChoice();

            switch (choice) {
                case 1:
                    addNewProduct();
                    break;
                case 2:
                    viewAllProducts();
                    break;
                case 3:
                    searchByPriceRange();
                    break;
                case 4:
                    searchByRating();
                    break;
                case 5:
                    searchByCategory();
                    break;
                case 6:
                    viewProductsWithDetails();
                    break;
                case 7:
                    viewAvailableProducts();
                    break;
                case 8:
                    callStoredProcedure();
                    break;
                case 9:
                    updateProductMenu();
                    break;
                case 10:
                    deleteProductMenu();
                    break;
                case 11:
                    addNewSupplier();
                    break;
                case 12:
                    viewAllSuppliers();
                    break;
                case 13:
                    updateSupplierMenu();
                    break;
                case 14:
                    deleteSupplierMenu();
                    break;
                case 15:
                    System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
                    System.out.println("║  Thank you for using E-commerce Product Catalog System!        ║");
                    System.out.println("║  Session Ended Successfully                                    ║");
                    System.out.println("╚══════════════════════════════════════════════════════════════╝\n");
                    running = false;
                    break;
                default:
                    System.out.println("✗ Invalid choice! Please select an option from 1-15.\n");
            }
        }
    }

    /**
     * Display main menu
     */
    private static void displayMainMenu() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                    MAIN MENU                                ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║   PRODUCT MANAGEMENT                                       ║");
        System.out.println("║  1. Add New Product                                        ║");
        System.out.println("║  2. View All Products                                      ║");
        System.out.println("║  3. Search Products by Price Range                         ║");
        System.out.println("║  4. Search Products by Rating                              ║");
        System.out.println("║  5. Search Products by Category                            ║");
        System.out.println("║  6. View Products with Category & Supplier (JOIN)          ║");
        System.out.println("║  7. View Available Products (In Stock - VIEW)              ║");
        System.out.println("║  8. Get Products by Category (Stored Procedure)            ║");
        System.out.println("║  9. Update Product Details                                 ║");
        System.out.println("║ 10. Delete Product                                         ║");
        System.out.println("║                                                            ║");
        System.out.println("║   SUPPLIER MANAGEMENT                                      ║");
        System.out.println("║ 11. Add New Supplier                                       ║");
        System.out.println("║ 12. View All Suppliers                                     ║");
        System.out.println("║ 13. Update Supplier Details                                ║");
        System.out.println("║ 14. Delete Supplier                                        ║");
        System.out.println("║                                                            ║");
        System.out.println("║ 15. Exit                                                   ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.print("Enter your choice (1-15): ");
    }

    /**
     * Get user menu choice
     */
    private static int getUserChoice() {
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            return choice;
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter a valid number.\n");
            return -1;
        }
    }

    /**
     * Add a new product to the database
     */
    private static void addNewProduct() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║        ADD NEW PRODUCT                    ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            System.out.print("Enter Product Name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("✗ Product name cannot be empty!");
                return;
            }

            System.out.print("Enter Product Price: ");
            double price = Double.parseDouble(scanner.nextLine());
            if (price < 0) {
                System.out.println("✗ Price cannot be negative!");
                return;
            }

            System.out.print("Enter Product Rating (0.0 - 5.0): ");
            double rating = Double.parseDouble(scanner.nextLine());
            if (rating < 0 || rating > 5) {
                System.out.println("✗ Rating must be between 0.0 and 5.0!");
                return;
            }

            System.out.print("Enter Stock Quantity: ");
            int stock = Integer.parseInt(scanner.nextLine());
            if (stock < 0) {
                System.out.println("✗ Stock cannot be negative!");
                return;
            }

            displayCategories();
            System.out.print("Enter Category ID: ");
            int categoryId = Integer.parseInt(scanner.nextLine());

            displaySuppliers();
            System.out.print("Enter Supplier ID: ");
            int supplierId = Integer.parseInt(scanner.nextLine());

            Product product = new Product(name, price, rating, stock, categoryId, supplierId);
            boolean success = productDAO.addProduct(product);
            
            if (success) {
                System.out.println("\n✓ Product added successfully!");
                System.out.println("  Details: " + product);
            } else {
                System.out.println("✗ Failed to add product!");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input format! Please enter correct data types.");
        }
    }

    /**
     * View all products from the database
     */
    private static void viewAllProducts() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║        ALL PRODUCTS IN DATABASE           ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        List<Product> products = productDAO.getAllProducts();
        
        if (products.isEmpty()) {
            System.out.println("\nℹ Database is empty. No products currently available.");
        } else {
            System.out.println("\n┌─────┬────────────────────┬─────────┬────────┬────────┬───────┬───────┐");
            System.out.println("│ ID  │ Name               │ Price   │ Rating │ Stock  │ Cat.  │ Sup.  │");
            System.out.println("├─────┼────────────────────┼─────────┼────────┼────────┼───────┼───────┤");
            
            for (Product p : products) {
                System.out.printf("│ %-3d │ %-18s │ $%-5.2f │ %-6.1f │ %6d │ %5d │ %5d │\n",
                    p.getProductId(),
                    truncateString(p.getProductName(), 18),
                    p.getPrice(),
                    p.getRating(),
                    p.getStock(),
                    p.getCategoryId(),
                    p.getSupplierId());
            }
            System.out.println("└─────┴────────────────────┴─────────┴────────┴────────┴───────┴───────┘");
        }
    }

    /**
     * Search products by price range
     */
    private static void searchByPriceRange() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║     SEARCH BY PRICE RANGE                 ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            System.out.print("Enter Minimum Price: $");
            double minPrice = Double.parseDouble(scanner.nextLine());
            
            System.out.print("Enter Maximum Price: $");
            double maxPrice = Double.parseDouble(scanner.nextLine());
            
            if (minPrice < 0 || maxPrice < 0 || minPrice > maxPrice) {
                System.out.println("✗ Invalid price range!");
                return;
            }
            
            List<Product> products = productDAO.searchByPriceRange(minPrice, maxPrice);
            displayProductsList(products);
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter valid numbers.");
        }
    }

    /**
     * Search products by rating
     */
    private static void searchByRating() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║     SEARCH BY RATING                      ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            System.out.print("Enter Minimum Rating (0.0 - 5.0): ");
            double rating = Double.parseDouble(scanner.nextLine());
            
            if (rating < 0 || rating > 5) {
                System.out.println("✗ Rating must be between 0.0 and 5.0!");
                return;
            }
            
            List<Product> products = productDAO.searchByRating(rating);
            displayProductsList(products);
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter a valid number.");
        }
    }

    /**
     * Search products by category
     */
    private static void searchByCategory() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║     SEARCH BY CATEGORY                    ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            displayCategories();
            System.out.print("Enter Category ID to search: ");
            int categoryId = Integer.parseInt(scanner.nextLine());
            
            List<Product> products = productDAO.searchByCategory(categoryId);
            displayProductsList(products);
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter a valid category ID.");
        }
    }

    /**
     * View products with category and supplier information (JOIN query)
     */
    private static void viewProductsWithDetails() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║     PRODUCTS WITH CATEGORY & SUPPLIER (JOIN QUERY)        ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        
        List<Product> products = productDAO.getProductsWithCategoryAndSupplier();
        
        if (products.isEmpty()) {
            System.out.println("\nℹ No products found.");
        } else {
            System.out.println();
            int count = 1;
            for (Product p : products) {
                System.out.println("┌─────────────────────────────────────────────────┐");
                System.out.printf("│ Product #%d: %s\n", count, p.getProductId());
                System.out.printf("│ Name:      %s\n", p.getProductName());
                System.out.printf("│ Price:     $%.2f\n", p.getPrice());
                System.out.printf("│ Rating:    %.1f/5.0\n", p.getRating());
                System.out.printf("│ Stock:     %d (%s)\n", p.getStock(), p.getStockStatus());
                System.out.printf("│ Category:  %s (ID: %d)\n", p.getCategoryName() != null ? p.getCategoryName() : "N/A", p.getCategoryId());
                System.out.printf("│ Supplier:  %s (ID: %d)\n", p.getSupplierName() != null ? p.getSupplierName() : "N/A", p.getSupplierId());
                System.out.println("└─────────────────────────────────────────────────┘");
                count++;
            }
        }
    }

    /**
     * View available products (using VIEW)
     */
    private static void viewAvailableProducts() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║    AVAILABLE PRODUCTS (Stock > 0) - VIEW  ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        List<Product> products = productDAO.getAvailableProducts();
        
        if (products.isEmpty()) {
            System.out.println("\nℹ No products currently in stock.");
        } else {
            System.out.println("\n┌─────┬────────────────────┬─────────┬────────┬────────┐");
            System.out.println("│ ID  │ Name               │ Price   │ Rating │ Stock  │");
            System.out.println("├─────┼────────────────────┼─────────┼────────┼────────┤");
            
            for (Product p : products) {
                System.out.printf("│ %-3d │ %-18s │ $%-5.2f │ %-6.1f │ %6d │\n",
                    p.getProductId(),
                    truncateString(p.getProductName(), 18),
                    p.getPrice(),
                    p.getRating(),
                    p.getStock());
            }
            System.out.println("└─────┴────────────────────┴─────────┴────────┴────────┘");
        }
    }

    /**
     * Call stored procedure to get products by category
     */
    private static void callStoredProcedure() {
        System.out.println("\n╔═════════════════════════════════════════════════════╗");
        System.out.println("║   STORED PROCEDURE: Get Products by Category         ║");
        System.out.println("╚═════════════════════════════════════════════════════╝");
        
        try {
            displayCategories();
            System.out.print("Enter Category ID: ");
            int categoryId = Integer.parseInt(scanner.nextLine());
            
            List<Product> products = productDAO.callStoredProcedure(categoryId);
            displayProductsList(products);
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter a valid category ID.");
        }
    }

    /**
     * Display products list in formatted table
     */
    private static void displayProductsList(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("\nℹ No products found matching your criteria.");
        } else {
            System.out.println("\n┌─────┬────────────────────┬─────────┬────────┬────────┐");
            System.out.println("│ ID  │ Name               │ Price   │ Rating │ Stock  │");
            System.out.println("├─────┼────────────────────┼─────────┼────────┼────────┤");
            
            for (Product p : products) {
                System.out.printf("│ %-3d │ %-18s │ $%-5.2f │ %-6.1f │ %6d │\n",
                    p.getProductId(),
                    truncateString(p.getProductName(), 18),
                    p.getPrice(),
                    p.getRating(),
                    p.getStock());
            }
            System.out.println("└─────┴────────────────────┴─────────┴────────┴────────┘");
        }
    }

    /**
     * Update product details
     */
    private static void updateProductMenu() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║        UPDATE PRODUCT DETAILS             ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            System.out.print("Enter Product ID to update: ");
            int productId = Integer.parseInt(scanner.nextLine());
            
            Product existingProduct = productDAO.getProductById(productId);
            if (existingProduct == null) {
                System.out.println("✗ Product not found!");
                return;
            }
            
            System.out.println("\nCurrent Details:");
            System.out.println("  Name: " + existingProduct.getProductName());
            System.out.println("  Price: $" + existingProduct.getPrice());
            System.out.println("  Rating: " + existingProduct.getRating());
            System.out.println("  Stock: " + existingProduct.getStock());
            
            System.out.print("\nEnter New Product Name (or press Enter to keep): ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = existingProduct.getProductName();
            
            System.out.print("Enter New Product Price (or press Enter to keep): ");
            double price = existingProduct.getPrice();
            String priceInput = scanner.nextLine().trim();
            if (!priceInput.isEmpty()) {
                price = Double.parseDouble(priceInput);
            }
            
            System.out.print("Enter New Rating (or press Enter to keep): ");
            double rating = existingProduct.getRating();
            String ratingInput = scanner.nextLine().trim();
            if (!ratingInput.isEmpty()) {
                rating = Double.parseDouble(ratingInput);
            }
            
            System.out.print("Enter New Stock Quantity (or press Enter to keep): ");
            int stock = existingProduct.getStock();
            String stockInput = scanner.nextLine().trim();
            if (!stockInput.isEmpty()) {
                stock = Integer.parseInt(stockInput);
            }
            
            Product updatedProduct = new Product(productId, name, price, rating, stock,
                    existingProduct.getCategoryId(), existingProduct.getSupplierId());
            
            boolean success = productDAO.updateProduct(updatedProduct);
            if (success) {
                System.out.println("\n✓ Product updated successfully!");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input format!");
        }
    }

    /**
     * Delete product
     */
    private static void deleteProductMenu() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║        DELETE PRODUCT                     ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            System.out.print("Enter Product ID to delete: ");
            int productId = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Are you sure? (yes/no): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if (confirm.equals("yes")) {
                boolean success = productDAO.deleteProduct(productId);
                if (!success) {
                    System.out.println("✗ Product not found!");
                }
            } else {
                System.out.println("ℹ Deletion cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter a valid product ID.");
        }
    }

    /**
     * Add a new supplier to the database
     */
    private static void addNewSupplier() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║        ADD NEW SUPPLIER                   ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            System.out.print("Enter Supplier Name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("✗ Supplier name cannot be empty!");
                return;
            }

            System.out.print("Enter Contact Email: ");
            String email = scanner.nextLine().trim();
            if (email.isEmpty() || !email.contains("@")) {
                System.out.println("✗ Please enter a valid email address!");
                return;
            }

            Supplier supplier = new Supplier(name, email);
            boolean success = supplierDAO.addSupplier(supplier);
            
            if (success) {
                System.out.println("\n✓ Supplier added successfully!");
                System.out.println("  Details: " + supplier);
            } else {
                System.out.println("✗ Failed to add supplier!");
            }
        } catch (Exception e) {
            System.out.println("✗ Invalid input! Please try again.");
        }
    }

    /**
     * View all suppliers from the database
     */
    private static void viewAllSuppliers() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║       ALL SUPPLIERS IN DATABASE           ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        
        if (suppliers.isEmpty()) {
            System.out.println("\nℹ Database is empty. No suppliers currently available.");
        } else {
            System.out.println("\n┌────────┬──────────────────────┬──────────────────────┐");
            System.out.println("│ ID     │ Name                 │ Email                │");
            System.out.println("├────────┼──────────────────────┼──────────────────────┤");
            
            for (Supplier s : suppliers) {
                System.out.printf("│ %-6d │ %-20s │ %-20s │\n",
                    s.getSupplierId(),
                    truncateString(s.getSupplierName(), 20),
                    truncateString(s.getContactEmail(), 20));
            }
            System.out.println("└────────┴──────────────────────┴──────────────────────┘");
        }
    }

    /**
     * Update supplier details
     */
    private static void updateSupplierMenu() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║      UPDATE SUPPLIER DETAILS              ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            System.out.print("Enter Supplier ID to update: ");
            int supplierId = Integer.parseInt(scanner.nextLine());
            
            Supplier existingSupplier = supplierDAO.getSupplierById(supplierId);
            if (existingSupplier == null) {
                System.out.println("✗ Supplier not found!");
                return;
            }
            
            System.out.println("\nCurrent Details:");
            System.out.println("  Name: " + existingSupplier.getSupplierName());
            System.out.println("  Email: " + existingSupplier.getContactEmail());
            
            System.out.print("\nEnter New Supplier Name (or press Enter to keep): ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = existingSupplier.getSupplierName();
            
            System.out.print("Enter New Email (or press Enter to keep): ");
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                email = existingSupplier.getContactEmail();
            } else if (!email.contains("@")) {
                System.out.println("✗ Invalid email format!");
                return;
            }
            
            Supplier updatedSupplier = new Supplier(supplierId, name, email);
            boolean success = supplierDAO.updateSupplier(updatedSupplier);
            
            if (success) {
                System.out.println("\n✓ Supplier updated successfully!");
            } else {
                System.out.println("✗ Failed to update supplier!");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input format!");
        }
    }

    /**
     * Delete supplier
     */
    private static void deleteSupplierMenu() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║        DELETE SUPPLIER                    ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            System.out.print("Enter Supplier ID to delete: ");
            int supplierId = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Are you sure? (yes/no): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if (confirm.equals("yes")) {
                boolean success = supplierDAO.deleteSupplier(supplierId);
                if (!success) {
                    System.out.println("✗ Supplier not found!");
                }
            } else {
                System.out.println("ℹ Deletion cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter a valid supplier ID.");
        }
    }

    /**
     * Display all categories
     */
    private static void displayCategories() {
        List<Category> categories = productDAO.getAllCategories();
        if (!categories.isEmpty()) {
            System.out.println("\nAvailable Categories:");
            System.out.println("┌────────┬──────────────────────┐");
            System.out.println("│ ID     │ Name                 │");
            System.out.println("├────────┼──────────────────────┤");
            for (Category c : categories) {
                System.out.printf("│ %-6d │ %-20s │\n", c.getCategoryId(), 
                    truncateString(c.getCategoryName(), 20));
            }
            System.out.println("└────────┴──────────────────────┘");
        }
    }

    /**
     * Display all suppliers
     */
    private static void displaySuppliers() {
        List<Supplier> suppliers = productDAO.getAllSuppliers();
        if (!suppliers.isEmpty()) {
            System.out.println("\nAvailable Suppliers:");
            System.out.println("┌────────┬──────────────────────┬──────────────────────┐");
            System.out.println("│ ID     │ Name                 │ Email                │");
            System.out.println("├────────┼──────────────────────┼──────────────────────┤");
            for (Supplier s : suppliers) {
                System.out.printf("│ %-6d │ %-20s │ %-20s │\n", s.getSupplierId(),
                    truncateString(s.getSupplierName(), 20),
                    truncateString(s.getContactEmail(), 20));
            }
            System.out.println("└────────┴──────────────────────┴──────────────────────┘");
        }
    }

    /**
     * Truncate string to specified length
     */
    private static String truncateString(String str, int maxLength) {
        if (str == null) {
            return "";
        }
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}
