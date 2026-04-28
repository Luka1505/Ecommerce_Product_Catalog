package com.ecommerce.model;

/**
 * Product Model Class
 * Represents a product in the E-commerce application.
 * Maps to products table: product_id, product_name, price, rating, stock, category_id, supplier_id
 * This is a POJO (Plain Old Java Object) class.
 */
public class Product {
    private int productId;
    private String productName;
    private double price;
    private double rating;
    private int stock;
    private int categoryId;
    private int supplierId;
    
    // Join fields (optional, for displaying category and supplier names)
    private String categoryName;
    private String supplierName;

    // Constructor 1: No-argument constructor
    public Product() {
    }

    // Constructor 2: Constructor with all parameters (for database retrieval)
    public Product(int productId, String productName, double price, double rating, int stock, int categoryId, int supplierId) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.rating = rating;
        this.stock = stock;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
    }

    // Constructor 3: Constructor without productId (for new products)
    public Product(String productName, double price, double rating, int stock, int categoryId, int supplierId) {
        this.productName = productName;
        this.price = price;
        this.rating = rating;
        this.stock = stock;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
    }

    // Constructor 4: For JOIN queries with category and supplier names
    public Product(int productId, String productName, double price, double rating, int stock, int categoryId, int supplierId, String categoryName, String supplierName) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.rating = rating;
        this.stock = stock;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.categoryName = categoryName;
        this.supplierName = supplierName;
    }

    // ============ Getters and Setters ============
    
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    /**
     * Get stock status
     * @return "In Stock" or "Out of Stock"
     */
    public String getStockStatus() {
        return stock > 0 ? "In Stock" : "Out of Stock";
    }

    // toString method for better display
    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", price=" + price +
                ", rating=" + rating +
                ", stock=" + stock +
                ", categoryId=" + categoryId +
                ", supplierId=" + supplierId +
                '}';
    }

    /**
     * Detailed string representation including category and supplier names
     */
    public String toDetailedString() {
        return String.format("ID: %d | Name: %s | Price: %.2f | Rating: %.1f | Stock: %d (%s) | Category: %s | Supplier: %s",
                productId, productName, price, rating, stock, getStockStatus(),
                categoryName != null ? categoryName : "N/A",
                supplierName != null ? supplierName : "N/A");
    }
}
