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
CREATE TABLE works(
 staff_id         INT NOT NULL,
 branch_id        INT NOT NULL,
 start_date       DATE NOT NULL,
 PRIMARY KEY(staff_id,branch_id),
 FOREIGN KEY(staff_id)  REFERENCES Staff(staff_id)   ON DELETE CASCADE ,
 FOREIGN KEY(branch_id) REFERENCES Branch(branch_id) ON DELETE CASCADE
);

-- Ingredient
CREATE TABLE Ingredient(
 ingredient_id  INT AUTO_INCREMENT,
 name           VARCHAR(30)   NOT NULL,
 unit           VARCHAR(30)   NOT NULL,
 unit_cost      NUMERIC(8,2)  NOT NULL,
 quantity       NUMERIC(10,2) NOT NULL,
 reorder_level  NUMERIC(10,2) NOT NULL,
 warehouse_id   INT           NOT NULL,
 PRIMARY KEY(ingredient_id),
 FOREIGN KEY(warehouse_id) REFERENCES Warehouse(warehouse_id) 
);

-- Purchase_Order
CREATE TABLE Purchase_order(
 order_id     INT AUTO_INCREMENT,
 order_date   DATE,
 total_amount NUMERIC(8,2),
 supplier_id   INT NOT NULL,
 staff_id     INT NOT NULL,
 warehouse_id INT NOT NULL,
 PRIMARY KEY(order_id),
 FOREIGN KEY(supplier_id)  REFERENCES Supplier(supplier_id),
 FOREIGN KEY(staff_id)     REFERENCES Staff(staff_id),
 FOREIGN KEY(warehouse_id) REFERENCES Warehouse(warehouse_id)
);

-- Order_Item
CREATE TABLE Order_Item (
 order_id       INT,
 order_item_id  INT,
 ingredient_id  INT NOT NULL,
 unit_price     NUMERIC(5,2) NOT NULL,
 quantity       NUMERIC(10,2),
 PRIMARY KEY (order_id, order_item_id),
 FOREIGN KEY (order_id) REFERENCES Purchase_order(order_id) ON DELETE CASCADE,
 FOREIGN KEY (ingredient_id) REFERENCES Ingredient(ingredient_id)
);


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

