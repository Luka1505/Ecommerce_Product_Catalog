package com.ecommerce.dao;

import com.ecommerce.model.Supplier;
import com.ecommerce.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SupplierDAO - Data Access Object for Supplier Entity
 * Handles all database operations for Supplier including:
 * - Add new supplier
 * - Retrieve suppliers
 * - Update supplier details
 * - Delete supplier
 * Uses PreparedStatement to prevent SQL injection.
 */
public class SupplierDAO {

    /**
     * Add a new supplier to the database
     * @param supplier Supplier object to be added
     * @return true if supplier added successfully, false otherwise
     */
    public boolean addSupplier(Supplier supplier) {
        String query = "INSERT INTO supplier (supplier_name, contact_email) VALUES (?, ?)";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            
            pstmt.setString(1, supplier.getSupplierName());
            pstmt.setString(2, supplier.getContactEmail());
            
            int rowsInserted = pstmt.executeUpdate();
            
            if (rowsInserted > 0) {
                System.out.println("✓ Supplier added successfully: " + supplier.getSupplierName());
                return true;
            } else {
                System.out.println("✗ Failed to add supplier");
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error adding supplier: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Get all suppliers from the database
     * @return List of all Supplier objects
     */
    public List<Supplier> getAllSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();
        String query = "SELECT * FROM supplier ORDER BY supplier_name ASC";
        Connection connection = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(query);
            
            if (!rs.isBeforeFirst()) {
                System.out.println("ℹ No suppliers found in database");
                return suppliers;
            }
            
            while (rs.next()) {
                Supplier supplier = new Supplier(
                    rs.getInt("supplier_id"),
                    rs.getString("supplier_name"),
                    rs.getString("contact_email")
                );
                suppliers.add(supplier);
            }
            
            System.out.println("✓ Retrieved " + suppliers.size() + " supplier(s) from database");
            
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving suppliers: " + e.getMessage());
        } finally {
            closeResources(connection, stmt, rs);
        }
        
        return suppliers;
    }

    /**
     * Get supplier by ID
     * @param supplierId ID of supplier to retrieve
     * @return Supplier object if found, null otherwise
     */
    public Supplier getSupplierById(int supplierId) {
        String query = "SELECT * FROM supplier WHERE supplier_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setInt(1, supplierId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Supplier supplier = new Supplier(
                    rs.getInt("supplier_id"),
                    rs.getString("supplier_name"),
                    rs.getString("contact_email")
                );
                System.out.println("✓ Supplier found (ID: " + supplierId + ")");
                return supplier;
            } else {
                System.out.println("ℹ Supplier not found (ID: " + supplierId + ")");
                return null;
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving supplier: " + e.getMessage());
            return null;
        } finally {
            closeResources(connection, pstmt, rs);
        }
    }

    /**
     * Update supplier details
     * @param supplier Supplier object with updated values (supplierId must be set)
     * @return true if supplier updated successfully, false otherwise
     */
    public boolean updateSupplier(Supplier supplier) {
        String query = "UPDATE supplier SET supplier_name = ?, contact_email = ? WHERE supplier_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            
            pstmt.setString(1, supplier.getSupplierName());
            pstmt.setString(2, supplier.getContactEmail());
            pstmt.setInt(3, supplier.getSupplierId());
            
            int rowsUpdated = pstmt.executeUpdate();
            
            if (rowsUpdated > 0) {
                System.out.println("✓ Supplier updated successfully (ID: " + supplier.getSupplierId() + ")");
                return true;
            } else {
                System.out.println("✗ Supplier not found (ID: " + supplier.getSupplierId() + ")");
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error updating supplier: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Delete a supplier by ID
     * @param supplierId ID of supplier to delete
     * @return true if supplier deleted successfully, false otherwise
     */
    public boolean deleteSupplier(int supplierId) {
        String query = "DELETE FROM supplier WHERE supplier_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setInt(1, supplierId);
            
            int rowsDeleted = pstmt.executeUpdate();
            
            if (rowsDeleted > 0) {
                System.out.println("✓ Supplier deleted successfully (ID: " + supplierId + ")");
                return true;
            } else {
                System.out.println("✗ Supplier not found (ID: " + supplierId + ")");
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error deleting supplier: " + e.getMessage());
            return false;
        } finally {
            closeResources(connection, pstmt);
        }
    }

    /**
     * Search suppliers by name (case-insensitive)
     * @param supplierName Name of supplier to search
     * @return List of matching Supplier objects
     */
    public List<Supplier> searchSupplierByName(String supplierName) {
        List<Supplier> suppliers = new ArrayList<>();
        String query = "SELECT * FROM supplier WHERE LOWER(supplier_name) LIKE LOWER(?)";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getConnection();
            pstmt = connection.prepareStatement(query);
            pstmt.setString(1, "%" + supplierName + "%");
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Supplier supplier = new Supplier(
                    rs.getInt("supplier_id"),
                    rs.getString("supplier_name"),
                    rs.getString("contact_email")
                );
                suppliers.add(supplier);
            }
            
            if (suppliers.isEmpty()) {
                System.out.println("ℹ No suppliers found with name: " + supplierName);
            } else {
                System.out.println("✓ Found " + suppliers.size() + " supplier(s) matching: " + supplierName);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error searching supplier by name: " + e.getMessage());
        } finally {
            closeResources(connection, pstmt, rs);
        }
        
        return suppliers;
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
}
