# E-Commerce Product Catalog

## Overview

This project is a Java + MySQL based E-commerce Product Catalog system. It allows users to manage products, categories, and suppliers through a console application, while using SQL for filtering, joins, indexing, views, stored procedures, and trigger-based stock tracking.

## Core Features

- Product management with category and supplier mapping
- Supplier management system
- Search and filter products by:
  - price range
  - rating
  - category
  - product name
- Real-time availability tracking using `stock`
- `AvailableProducts` view for in-stock items
- Stored procedure: `GetProductsByCategory`
- Join-based product listing with category and supplier details
- Indexed product search on price and rating
- Trigger-based stock update logging with `StockLog`

## Technology Stack

- Java
- JDBC
- MySQL
- SQL

## Project Structure

```text
ECommerceApp/
|-- src/com/ecommerce/model/
|   |-- Product.java
|   |-- Category.java
|   `-- Supplier.java
|-- src/com/ecommerce/db/
|   `-- DBConnection.java
|-- src/com/ecommerce/dao/
|   |-- ProductDAO.java
|   `-- SupplierDAO.java
|-- src/com/ecommerce/main/
|   `-- Main.java
|-- lib/
|   `-- mysql-connector-j-9.6.0.jar
|-- database_setup.sql
|-- compile.bat
`-- run.bat
```

## Database Setup

`database_setup.sql` creates the full project schema in `ecommerce_db`, including:

- `Category`
- `Supplier`
- `Product`
- indexes on `Product(price)` and `Product(rating)`
- `AvailableProducts` view
- `GetProductsByCategory` stored procedure
- `StockLog` table
- `stock_update_trigger`

Run the SQL file in MySQL Workbench or a MySQL client before starting the Java program if your local database has not already been created.

## Connection Details

The application connects using JDBC in [DBConnection.java](c:\Users\yaswi\Desktop\DBMS_PROJECT\ECommerceApp\src\com\ecommerce\db\DBConnection.java:12).

- Database: `ecommerce_db`
- Host: `localhost`
- Port: `3306`

## How Data Is Stored

The Java application collects input in `Main.java`, creates model objects, and sends them to DAO classes. The DAO classes use JDBC `PreparedStatement`, `Statement`, and `CallableStatement` objects to execute SQL against MySQL.

Examples:

- Insert product: `ProductDAO.addProduct()`
- Search by price/rating/category: `ProductDAO`
- Supplier CRUD: `SupplierDAO`
- Stored procedure call: `ProductDAO.callStoredProcedure()`

## Key SQL Concepts Used

- joins
- indexes
- views
- stored procedures
- triggers
- aggregate queries
- subqueries

## Compile and Run

From the `ECommerceApp` folder:

```bat
compile.bat
run.bat
```

Or compile manually:

```bat
javac -d bin -cp "lib\mysql-connector-j-9.6.0.jar" src\com\ecommerce\model\*.java src\com\ecommerce\db\*.java src\com\ecommerce\dao\*.java src\com\ecommerce\main\*.java
java -cp "bin;lib\mysql-connector-j-9.6.0.jar" com.ecommerce.main.Main
```

## Notes

- If `ecommerce_db` already exists in your MySQL server, you do not need to rerun `database_setup.sql` every time.
- Keep `database_setup.sql` in the project so the database can be recreated for submission, testing, or demonstration.
