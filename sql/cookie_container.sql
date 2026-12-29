-- Cookie Container Management System
-- COMP333 project

-- 1. Create and use the database
DROP DATABASE IF EXISTS cookie_container;
CREATE DATABASE cookie_container;
USE cookie_container;


-- 2. Student A tables
-- Branch
CREATE TABLE Branch(
 branch_id INT AUTO_INCREMENT,
 name      VARCHAR(30) NOT NULL,
 city      VARCHAR(30) NOT NULL,
 address   VARCHAR(100) NOT NULL,
 phone     VARCHAR(20),
 type      VARCHAR(20) NOT NULL,
 PRIMARY KEY (branch_id)
);

-- Staff
CREATE TABLE Staff(
 staff_id INT AUTO_INCREMENT,
 name     VARCHAR(30)  NOT NULL,
 position VARCHAR(20)  NOT NULL,
 salary   NUMERIC(8,2) NOT NULL,
 phone    VARCHAR(20),
 hire_date DATE, 
 PRIMARY KEY(staff_id)
);

-- Supplier
CREATE TABLE Supplier(
 supplier_id INT AUTO_INCREMENT,
 name        VARCHAR(30) NOT NULL,
 phone       VARCHAR(20),   
 email       VARCHAR(40),
 address     VARCHAR(30),
 PRIMARY KEY(supplier_id)
);

-- Warehouse
CREATE TABLE Warehouse(
 warehouse_id    INT AUTO_INCREMENT,
 name            VARCHAR(30) ,
 location        VARCHAR(30),
 PRIMARY KEY(warehouse_id)
);

-- works

-- Ingredient

-- Purchase_Order

-- Order_Item


-- 3. Student B tables
-- Category

-- Dough_Type

-- Customer

-- Product

-- Production_Batch

-- stocks

-- Sale

-- Sale_Item


-- 4. Student A sample data


-- 5. Student B sample data

