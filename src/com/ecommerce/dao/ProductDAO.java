package com.ecommerce.dao;

import com.ecommerce.model.Product;
import com.ecommerce.model.Category;
import com.ecommerce.model.Supplier;
import com.ecommerce.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductDAO - Data Access Object for Product Entity
 * Handles all database operations for Product, including:
 * - Basic CRUD operations
 * - Advanced search (price range, rating)
 * - JOIN queries with Category and Supplier
 * - Stored procedure calls
 * - VIEW queries
 * Uses PreparedStatement to prevent SQL injection.
 */
public class ProductDAO {

    /**
     * Add a new product to the database
     * @param product Product object to be added
     * @return true if product added successfully, false otherwise
     */
    public boolean addProduct(Product product) {
        String query = "INSERT INTO product (product_name, price, rating, stock, category_id, supplier_id) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            
            // Set parameters using PreparedStatement to prevent SQL injection
            pstmt.setString(1, product.getProductName());
            pstmt.setDouble(2, product.getPrice());
            pstmt.setDouble(3, product.getRating());
            pstmt.setInt(4, product.getStock());
            pstmt.setInt(5, product.getCategoryId());
            pstmt.setInt(6, product.getSupplierId());
            
            int rowsInserted = pstmt.executeUpdate();
            
            if (rowsInserted > 0) {
                System.out.println("✓ Product added successfully: " + product.getProductName());
                return true;
            } else {
                System.out.println("✗ Failed to add product");
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error adding product: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Get all products from the database
     * @return List of all Product objects
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM product";
        Connection connection = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(query);
            
            if (!rs.isBeforeFirst()) {
                System.out.println("ℹ No products found in database");
                return products;
            }
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id")
                );
                products.add(product);
            }
            
            System.out.println("✓ Retrieved " + products.size() + " product(s) from database");
            
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving all products: " + e.getMessage());
        } finally {
            closeResources(connection, stmt, rs);
        }
        
        return products;
    }

    /**
     * Search products by name (case-insensitive)
     * @param productName Name of product to search
     * @return List of matching Product objects
     */
    public List<Product> searchProductByName(String productName) {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM product WHERE LOWER(product_name) LIKE LOWER(?)";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setString(1, "%" + productName + "%");
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id")
                );
                products.add(product);
            }
            
            if (products.isEmpty()) {
                System.out.println("ℹ No products found with name: " + productName);
            } else {
                System.out.println("✓ Found " + products.size() + " product(s) matching: " + productName);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error searching product by name: " + e.getMessage());
        } finally {
            closeResources(connection, pstmt, rs);
        }
        
        return products;
    }

    /**
     * Search products by category ID
     * @param categoryId Category ID to filter products
     * @return List of Product objects in that category
     */
    public List<Product> searchByCategory(int categoryId) {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM product WHERE category_id = ? ORDER BY product_name ASC";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setInt(1, categoryId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id")
                );
                products.add(product);
            }
            
            if (products.isEmpty()) {
                System.out.println("ℹ No products found in category ID: " + categoryId);
            } else {
                System.out.println("✓ Found " + products.size() + " product(s) in category ID: " + categoryId);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error searching product by category: " + e.getMessage());
        } finally {
            closeResources(connection, pstmt, rs);
        }
        
        return products;
    }

    /**
     * Get product by ID
     * @param productId ID of product to retrieve
     * @return Product object if found, null otherwise
     */
    public Product getProductById(int productId) {
        String query = "SELECT * FROM product WHERE product_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setInt(1, productId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id")
                );
                System.out.println("✓ Product found (ID: " + productId + ")");
                return product;
            } else {
                System.out.println("ℹ Product not found (ID: " + productId + ")");
                return null;
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving product: " + e.getMessage());
            return null;
        } finally {
            closeResources(connection, pstmt, rs);
        }
    }

    /**
     * Update product details
     * @param product Product object with updated values (productId must be set)
     * @return true if product updated successfully, false otherwise
     */
    public boolean updateProduct(Product product) {
        String query = "UPDATE product SET product_name = ?, price = ?, rating = ?, stock = ?, category_id = ?, supplier_id = ? WHERE product_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            
            pstmt.setString(1, product.getProductName());
            pstmt.setDouble(2, product.getPrice());
            pstmt.setDouble(3, product.getRating());
            pstmt.setInt(4, product.getStock());
            pstmt.setInt(5, product.getCategoryId());
            pstmt.setInt(6, product.getSupplierId());
            pstmt.setInt(7, product.getProductId());
            
            int rowsUpdated = pstmt.executeUpdate();
            
            if (rowsUpdated > 0) {
                System.out.println("✓ Product updated successfully (ID: " + product.getProductId() + ")");
                return true;
            } else {
                System.out.println("✗ Product not found (ID: " + product.getProductId() + ")");
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error updating product: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Delete a product by ID
     * @param productId ID of product to delete
     * @return true if product deleted successfully, false otherwise
     */
    public boolean deleteProduct(int productId) {
        String query = "DELETE FROM product WHERE product_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setInt(1, productId);
            
            int rowsDeleted = pstmt.executeUpdate();
            
            if (rowsDeleted > 0) {
                System.out.println("✓ Product deleted successfully (ID: " + productId + ")");
                return true;
            } else {
                System.out.println("✗ Product not found (ID: " + productId + ")");
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error deleting product: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Search products by price range
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @return List of products within price range
     */
    public List<Product> searchByPriceRange(double minPrice, double maxPrice) {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM product WHERE price >= ? AND price <= ? ORDER BY price ASC";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setDouble(1, minPrice);
            pstmt.setDouble(2, maxPrice);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id")
                );
                products.add(product);
            }
            
            if (products.isEmpty()) {
                System.out.println("ℹ No products found in price range: " + minPrice + " - " + maxPrice);
            } else {
                System.out.println("✓ Found " + products.size() + " product(s) in price range: " + minPrice + " - " + maxPrice);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error searching by price range: " + e.getMessage());
        } finally {
            closeResources(connection, pstmt, rs);
        }
        
        return products;
    }

    /**
     * Search products by minimum rating
     * @param minimumRating Minimum rating threshold
     * @return List of products with rating >= minimumRating
     */
    public List<Product> searchByRating(double minimumRating) {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM product WHERE rating >= ? ORDER BY rating DESC";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setDouble(1, minimumRating);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id")
                );
                products.add(product);
            }
            
            if (products.isEmpty()) {
                System.out.println("ℹ No products found with rating >= " + minimumRating);
            } else {
                System.out.println("✓ Found " + products.size() + " product(s) with rating >= " + minimumRating);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error searching by rating: " + e.getMessage());
        } finally {
            closeResources(connection, pstmt, rs);
        }
        
        return products;
    }

    /**
     * Get products with category and supplier information using JOIN
     * @return List of Product objects with category and supplier names populated
     */
    public List<Product> getProductsWithCategoryAndSupplier() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT p.product_id, p.product_name, p.price, p.rating, p.stock, p.category_id, p.supplier_id, " +
                       "c.category_name, s.supplier_name " +
                       "FROM product p " +
                       "LEFT JOIN category c ON p.category_id = c.category_id " +
                       "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id";
        Connection connection = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(query);
            
            if (!rs.isBeforeFirst()) {
                System.out.println("ℹ No products found");
                return products;
            }
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id"),
                    rs.getString("category_name"),
                    rs.getString("supplier_name")
                );
                products.add(product);
            }
            
            System.out.println("✓ Retrieved " + products.size() + " product(s) with category and supplier information");
            
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving products with category and supplier: " + e.getMessage());
        } finally {
            closeResources(connection, stmt, rs);
        }
        
        return products;
    }

    /**
     * Get available products using VIEW (AvailableProducts)
     * Available products are those with stock > 0
     * @return List of available Product objects
     */
    public List<Product> getAvailableProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM AvailableProducts";
        Connection connection = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(query);
            
            if (!rs.isBeforeFirst()) {
                System.out.println("ℹ No available products found");
                return products;
            }
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id")
                );
                products.add(product);
            }
            
            System.out.println("✓ Retrieved " + products.size() + " available product(s) from VIEW");
            
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving available products: " + e.getMessage());
        } finally {
            closeResources(connection, stmt, rs);
        }
        
        return products;
    }

    /**
     * Call stored procedure GetProductsByCategory
     * @param categoryId Category ID to filter products
     * @return List of products in the specified category
     */
    public List<Product> callStoredProcedure(int categoryId) {
        List<Product> products = new ArrayList<>();
        String query = "{CALL GetProductsByCategory(?)}";
        Connection connection = null;
        CallableStatement cstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            cstmt = connection.prepareCall(query);
            cstmt.setInt(1, categoryId);
            rs = cstmt.executeQuery();
            
            if (!rs.isBeforeFirst()) {
                System.out.println("ℹ No products found for category ID: " + categoryId);
                return products;
            }
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getDouble("rating"),
                    rs.getInt("stock"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id")
                );
                products.add(product);
            }
            
            System.out.println("✓ Retrieved " + products.size() + " product(s) from stored procedure for category: " + categoryId);
            
        } catch (SQLException e) {
            System.err.println("✗ Error calling stored procedure: " + e.getMessage());
        } finally {
            closeResources(connection, cstmt, rs);
        }
        
        return products;
    }

    /**
     * Get all categories from the database
     * @return List of Category objects
     */
    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        String query = "SELECT * FROM category";
        Connection connection = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Category category = new Category(
                    rs.getInt("category_id"),
                    rs.getString("category_name")
                );
                categories.add(category);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving categories: " + e.getMessage());
        } finally {
            closeResources(connection, stmt, rs);
        }
        
        return categories;
    }

    /**
     * Add a new category to the database
     * @param category Category object to be added
     * @return true if category added successfully, false otherwise
     */
    public boolean addCategory(Category category) {
        String query = "INSERT INTO category (category_name) VALUES (?)";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setString(1, category.getCategoryName());

            int rowsInserted = pstmt.executeUpdate();

            if (rowsInserted > 0) {
                System.out.println("✓ Category added successfully: " + category.getCategoryName());
                return true;
            } else {
                System.out.println("✗ Failed to add category");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("✗ Error adding category: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Get category by ID
     * @param categoryId ID of category to retrieve
     * @return Category object if found, null otherwise
     */
    public Category getCategoryById(int categoryId) {
        String query = "SELECT * FROM category WHERE category_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setInt(1, categoryId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Category(
                    rs.getInt("category_id"),
                    rs.getString("category_name")
                );
            }

        } catch (SQLException e) {
            System.err.println("✗ Error retrieving category: " + e.getMessage());
        } finally {
            closeResources(connection, pstmt, rs);
        }

        return null;
    }

    /**
     * Update category details
     * @param category Category object with updated values
     * @return true if category updated successfully, false otherwise
     */
    public boolean updateCategory(Category category) {
        String query = "UPDATE category SET category_name = ? WHERE category_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setString(1, category.getCategoryName());
            pstmt.setInt(2, category.getCategoryId());

            int rowsUpdated = pstmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("✓ Category updated successfully (ID: " + category.getCategoryId() + ")");
                return true;
            } else {
                System.out.println("✗ Category not found (ID: " + category.getCategoryId() + ")");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("✗ Error updating category: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Delete a category by ID
     * @param categoryId ID of category to delete
     * @return true if category deleted successfully, false otherwise
     */
    public boolean deleteCategory(int categoryId) {
        String query = "DELETE FROM category WHERE category_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setInt(1, categoryId);

            int rowsDeleted = pstmt.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("✓ Category deleted successfully (ID: " + categoryId + ")");
                return true;
            } else {
                System.out.println("✗ Category not found (ID: " + categoryId + ")");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("✗ Error deleting category: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Search categories by name
     * @param categoryName Category name to search
     * @return List of matching Category objects
     */
    public List<Category> searchCategoryByName(String categoryName) {
        List<Category> categories = new ArrayList<>();
        String query = "SELECT * FROM category WHERE LOWER(category_name) LIKE LOWER(?) ORDER BY category_name ASC";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setString(1, "%" + categoryName + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                categories.add(new Category(
                    rs.getInt("category_id"),
                    rs.getString("category_name")
                ));
            }

        } catch (SQLException e) {
            System.err.println("✗ Error searching category by name: " + e.getMessage());
        } finally {
            closeResources(connection, pstmt, rs);
        }

        return categories;
    }

    /**
     * Get all suppliers from the database
     * @return List of Supplier objects
     */
    public List<Supplier> getAllSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();
        String query = "SELECT * FROM supplier";
        Connection connection = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Supplier supplier = new Supplier(
                    rs.getInt("supplier_id"),
                    rs.getString("supplier_name"),
                    rs.getString("contact_email")
                );
                suppliers.add(supplier);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving suppliers: " + e.getMessage());
        } finally {
            closeResources(connection, stmt, rs);
        }
        
        return suppliers;
    }

    /**
     * Close database resources
     * @param connection Database connection
     * @param stmt SQL statement
     */
    private void closeResources(Connection connection, Statement stmt) {
        try {
            if (stmt != null) {
                stmt.close();
            }
        } catch (SQLException e) {
            System.err.println("✗ Error closing statement: " + e.getMessage());
        }
        
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("✗ Error closing connection: " + e.getMessage());
        }
    }

    /**
     * Close database resources with ResultSet
     * @param connection Database connection
     * @param stmt SQL statement
     * @param rs Result set
     */
    private void closeResources(Connection connection, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            System.err.println("✗ Error closing result set: " + e.getMessage());
        }
        
        closeResources(connection, stmt);
    }
}
