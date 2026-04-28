package com.ecommerce.model;

/**
 * Supplier Model Class
 * Represents a product supplier in the E-commerce application.
 * Maps to supplier table: supplier_id, supplier_name, contact_email
 * This is a POJO (Plain Old Java Object) class.
 */
public class Supplier {
    private int supplierId;
    private String supplierName;
    private String contactEmail;

    // Constructor 1: No-argument constructor
    public Supplier() {
    }

    // Constructor 2: Constructor with all parameters
    public Supplier(int supplierId, String supplierName, String contactEmail) {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.contactEmail = contactEmail;
    }

    // Constructor 3: Constructor without supplierId (for new suppliers)
    public Supplier(String supplierName, String contactEmail) {
        this.supplierName = supplierName;
        this.contactEmail = contactEmail;
    }

    // ============ Getters and Setters ============
    
    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    // toString method for better display
    @Override
    public String toString() {
        return "Supplier{" +
                "supplierId=" + supplierId +
                ", supplierName='" + supplierName + '\'' +
                ", contactEmail='" + contactEmail + '\'' +
                '}';
    }
}
