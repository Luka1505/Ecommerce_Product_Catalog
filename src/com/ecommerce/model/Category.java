package com.ecommerce.model;

/**
 * Category Model Class
 * Represents a product category in the E-commerce application.
 * Maps to category table: category_id, category_name
 * This is a POJO (Plain Old Java Object) class.
 */
public class Category {
    private int categoryId;
    private String categoryName;

    // Constructor 1: No-argument constructor
    public Category() {
    }

    // Constructor 2: Constructor with all parameters
    public Category(int categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    // Constructor 3: Constructor without categoryId (for new categories)
    public Category(String categoryName) {
        this.categoryName = categoryName;
    }

    // ============ Getters and Setters ============
    
    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    // toString method for better display
    @Override
    public String toString() {
        return "Category{" +
                "categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                '}';
    }
}
