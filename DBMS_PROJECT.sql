CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- =====================================
-- CATEGORY TABLE
-- =====================================
CREATE TABLE IF NOT EXISTS Category (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL
);

-- =====================================
-- SUPPLIER TABLE
-- =====================================
CREATE TABLE IF NOT EXISTS Supplier (
    supplier_id INT PRIMARY KEY AUTO_INCREMENT,
    supplier_name VARCHAR(100) NOT NULL,
    contact_email VARCHAR(100)
);

-- =====================================
-- PRODUCT TABLE
-- =====================================
CREATE TABLE IF NOT EXISTS Product (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    price DOUBLE,
    rating DOUBLE,
    stock INT,
    category_id INT,
    supplier_id INT,
    FOREIGN KEY (category_id) REFERENCES Category(category_id),
    FOREIGN KEY (supplier_id) REFERENCES Supplier(supplier_id)
);

-- =====================================
-- STOCKLOG TABLE
-- =====================================
CREATE TABLE IF NOT EXISTS StockLog (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT,
    old_stock INT,
    new_stock INT,
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES Product(product_id)
);

-- =====================================
-- INSERT DATA INTO CATEGORY TABLE
-- =====================================
INSERT INTO Category (category_name) VALUES
('Electronics'),
('Clothing'),
('Books');

-- =====================================
-- INSERT DATA INTO SUPPLIER TABLE
-- =====================================
INSERT INTO Supplier (supplier_name, contact_email) VALUES
('ABC Suppliers', 'abc@gmail.com'),
('XYZ Traders', 'xyz@gmail.com'),
('Global Mart', 'global@gmail.com');

-- =====================================
-- INSERT DATA INTO PRODUCT TABLE
-- =====================================
INSERT INTO Product (product_name, price, rating, stock, category_id, supplier_id) VALUES
('Laptop', 75000, 4.5, 10, 1, 1),
('Phone', 30000, 4.2, 25, 1, 2),
('T-Shirt', 500, 4.0, 50, 2, 2),
('Book', 300, 4.8, 20, 3, 3);

-- =====================================
-- CREATE INDEXES FOR PERFORMANCE
-- =====================================
CREATE INDEX idx_category_name ON Category(category_name);
CREATE INDEX idx_price ON Product(price);
CREATE INDEX idx_rating ON Product(rating);

-- =====================================
-- CREATE VIEWS
-- =====================================

-- View 1: Available Products
CREATE VIEW AvailableProducts AS
SELECT
    product_id,
    product_name,
    price,
    rating,
    stock,
    category_id,
    supplier_id
FROM Product
WHERE stock > 0;

-- View 2: Product Catalog with Details
CREATE VIEW ProductCatalog AS
SELECT
    p.product_id,
    p.product_name,
    p.price,
    p.rating,
    p.stock,
    c.category_name,
    s.supplier_name,
    s.contact_email
FROM Product p
INNER JOIN Category c ON p.category_id = c.category_id
INNER JOIN Supplier s ON p.supplier_id = s.supplier_id;



-- =====================================
-- CREATE STORED PROCEDURE
-- =====================================
DELIMITER //

DROP PROCEDURE IF EXISTS GetProductsByCategory//
CREATE PROCEDURE GetProductsByCategory(IN cat_id INT)
BEGIN
    SELECT * FROM Product WHERE category_id = cat_id;
END //

DELIMITER ;

-- =====================================
-- CREATE TRIGGER FOR STOCK LOG
-- =====================================
DELIMITER //

DROP TRIGGER IF EXISTS stock_update_trigger//
CREATE TRIGGER stock_update_trigger
AFTER UPDATE ON Product
FOR EACH ROW
BEGIN
    IF OLD.stock != NEW.stock THEN
        INSERT INTO StockLog(product_id, old_stock, new_stock)
        VALUES (OLD.product_id, OLD.stock, NEW.stock);
    END IF;
END //

DELIMITER ;

-- =====================================
-- VERIFICATION QUERIES
-- =====================================
SELECT * FROM Category;
SELECT * FROM Supplier;
SELECT * FROM Product;

SELECT product_id, product_name, price, rating, stock FROM Product WHERE category_id = 1;

SELECT product_name, price, stock FROM Product WHERE price > 5000 ORDER BY price DESC;

SELECT 
    COUNT(*) AS total_products,
    AVG(price) AS average_price,
    MIN(price) AS minimum_price,
    MAX(price) AS maximum_price,
    SUM(stock) AS total_stock
FROM Product;

SELECT 
    c.category_name,
    COUNT(p.product_id) AS product_count,
    AVG(p.rating) AS average_rating,
    AVG(p.price) AS average_price
FROM Product p
JOIN Category c ON p.category_id = c.category_id
GROUP BY c.category_id, c.category_name
ORDER BY average_rating DESC;

SELECT 
    s.supplier_id,
    s.supplier_name,
    COUNT(p.product_id) AS product_count,
    AVG(p.price) AS avg_price,
    MAX(p.rating) AS max_rating
FROM Supplier s
LEFT JOIN Product p ON s.supplier_id = p.supplier_id
GROUP BY s.supplier_id, s.supplier_name;

SELECT 
    p.product_id,
    p.product_name,
    p.price,
    p.rating,
    p.stock,
    c.category_name,
    s.supplier_name,
    s.contact_email
FROM Product p
INNER JOIN Category c ON p.category_id = c.category_id
INNER JOIN Supplier s ON p.supplier_id = s.supplier_id;

SELECT 
    s.supplier_name,
    p.product_name,
    p.price,
    p.rating
FROM Supplier s
LEFT JOIN Product p ON s.supplier_id = p.supplier_id
ORDER BY s.supplier_name, p.product_name;

SELECT 
    product_name,
    price,
    category_id
FROM Product
WHERE price > (SELECT AVG(price) FROM Product)
ORDER BY price DESC;

SELECT DISTINCT 
    c.category_id,
    c.category_name
FROM Category c
WHERE c.category_id IN (
    SELECT category_id 
    FROM Product 
    WHERE rating > 4.5
);

SELECT 
    p.product_name,
    p.price,
    s.supplier_name
FROM Product p
INNER JOIN Supplier s ON p.supplier_id = s.supplier_id
WHERE s.supplier_id IN (
    SELECT supplier_id 
    FROM Supplier 
    WHERE contact_email LIKE '%gmail.com%'
);





select * from category;
SELECT * FROM AvailableProducts;
SELECT * FROM ProductCatalog;
