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
 type      VARCHAR(60) NOT NULL,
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
 name            VARCHAR(30) NOT NULL,
 location        VARCHAR(30),
 branch_id       INT NOT NULL UNIQUE,
 PRIMARY KEY(warehouse_id),
 FOREIGN KEY(branch_id) REFERENCES Branch(branch_id)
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
CREATE TABLE Purchase_Order(
 order_id     INT AUTO_INCREMENT,
 order_date   DATE NOT NULL,
 total_amount NUMERIC(10,2),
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
 unit_price     NUMERIC(8,2) NOT NULL,
 quantity       NUMERIC(10,2) NOT NULL,
 PRIMARY KEY (order_id, order_item_id),
 FOREIGN KEY (order_id) REFERENCES Purchase_Order(order_id) ON DELETE CASCADE,
 FOREIGN KEY (ingredient_id) REFERENCES Ingredient(ingredient_id)
);


-- 3. Student B tables
-- Category
CREATE TABLE Category(
 category_id INT AUTO_INCREMENT,
 name        VARCHAR(30) NOT NULL,
 description VARCHAR(100),
 PRIMARY KEY(category_id)
);

-- Dough_Type
CREATE TABLE Dough_Type(
 dough_type_id INT AUTO_INCREMENT,
 name          VARCHAR(30) NOT NULL,
 unit          VARCHAR(30) NOT NULL,
 PRIMARY KEY(dough_type_id)
);

-- Customer
CREATE TABLE Customer(
 customer_id INT AUTO_INCREMENT,
 name        VARCHAR(30) NOT NULL,
 phone       VARCHAR(20),
 email       VARCHAR(40),
 PRIMARY KEY(customer_id)
);

-- Product
CREATE TABLE Product(
 product_id    INT AUTO_INCREMENT,
 name          VARCHAR(30)  NOT NULL,
 description   VARCHAR(100),
 price         NUMERIC(8,2) NOT NULL,
 category_id   INT NOT NULL,
 dough_type_id INT NOT NULL,
 PRIMARY KEY(product_id),
 FOREIGN KEY(category_id)   REFERENCES Category(category_id),
 FOREIGN KEY(dough_type_id) REFERENCES Dough_Type(dough_type_id)
);

-- Production_Batch
CREATE TABLE Production_Batch(
 batch_id          INT AUTO_INCREMENT,
 batch_date        DATE NOT NULL,
 quantity_produced NUMERIC(10,2) NOT NULL,
 dough_type_id     INT NOT NULL,
 branch_id         INT NOT NULL,
 staff_id          INT NOT NULL,
 PRIMARY KEY(batch_id),
 FOREIGN KEY(dough_type_id) REFERENCES Dough_Type(dough_type_id),
 FOREIGN KEY(branch_id)     REFERENCES Branch(branch_id),
 FOREIGN KEY(staff_id)      REFERENCES Staff(staff_id)
);

-- stocks
CREATE TABLE stocks(
 branch_id     INT NOT NULL,
 product_id    INT NOT NULL,
 quantity      INT NOT NULL,
 reorder_level INT NOT NULL,
 last_updated  DATE,
 PRIMARY KEY(branch_id, product_id),
 FOREIGN KEY(branch_id)  REFERENCES Branch(branch_id)   ON DELETE CASCADE,
 FOREIGN KEY(product_id) REFERENCES Product(product_id) ON DELETE CASCADE
);

-- Sale
CREATE TABLE Sale(
 sale_id        INT AUTO_INCREMENT,
 sale_date      DATE NOT NULL,
 payment_method VARCHAR(20) NOT NULL,
 total_amount   NUMERIC(10,2),
 customer_id    INT NOT NULL,
 staff_id       INT NOT NULL,
 branch_id      INT NOT NULL,
 PRIMARY KEY(sale_id),
 FOREIGN KEY(customer_id) REFERENCES Customer(customer_id),
 FOREIGN KEY(staff_id)    REFERENCES Staff(staff_id),
 FOREIGN KEY(branch_id)   REFERENCES Branch(branch_id)
);

-- Sale_Item
CREATE TABLE Sale_Item(
 sale_id      INT,
 sale_item_id INT,
 product_id   INT NOT NULL,
 unit_price   NUMERIC(8,2) NOT NULL,
 quantity     INT NOT NULL,
 PRIMARY KEY(sale_id, sale_item_id),
 FOREIGN KEY(sale_id)    REFERENCES Sale(sale_id) ON DELETE CASCADE,
 FOREIGN KEY(product_id) REFERENCES Product(product_id)
);


-- 4. Student A sample data
INSERT INTO Branch (name, city, address, phone, type) VALUES ('Cookie Container Main', 'Ramallah', 'Main Street', '0590000001', 'Dough preparation and sales');
INSERT INTO Branch (name, city, address, phone, type) VALUES ('Cookie Container 2', 'Ramallah', 'University Street', '0590000002', 'Baking and sales');

INSERT INTO Staff (name, position, salary, phone, hire_date) VALUES ('Ali Abu Al-rub', 'Manager', 6000.00, '0590000010', '2023-01-01');
INSERT INTO Staff (name, position, salary, phone, hire_date) VALUES ('Sara Ahmad', 'Baker', 3200.00, '0590000011', '2023-03-15');
INSERT INTO Staff (name, position, salary, phone, hire_date) VALUES ('Omar Khalil', 'Baker', 3000.00, '0590000012', '2024-02-01');
INSERT INTO Staff (name, position, salary, phone, hire_date) VALUES ('Lina Saleh', 'Cashier', 2500.00, '0590000013', '2024-06-10');
INSERT INTO Staff (name, position, salary, phone, hire_date) VALUES ('Yousef Nasser', 'Cashier', 2500.00, '0590000014', '2025-01-20');
INSERT INTO Staff (name, position, salary, phone, hire_date) VALUES ('Huda Mansour', 'Dough Maker', 2800.00, '0590000015', '2025-04-05');

INSERT INTO Supplier (name, phone, email, address) VALUES ('Golden Flour Company', '0590000020', 'flour@example.com', 'Nablus');
INSERT INTO Supplier (name, phone, email, address) VALUES ('Sweet Sugar Trading', '0590000021', 'sugar@example.com', 'Ramallah');
INSERT INTO Supplier (name, phone, email, address) VALUES ('Fresh Dairy Farm', '0590000022', 'dairy@example.com', 'Hebron');
INSERT INTO Supplier (name, phone, email, address) VALUES ('Choco World', '0590000023', 'choco@example.com', 'Bethlehem');

INSERT INTO Warehouse (name, location, branch_id) VALUES ('Main Warehouse', 'Behind the main branch', 1);

INSERT INTO works (staff_id, branch_id, start_date) VALUES (1, 1, '2023-01-01');
INSERT INTO works (staff_id, branch_id, start_date) VALUES (1, 2, '2024-02-01');
INSERT INTO works (staff_id, branch_id, start_date) VALUES (2, 1, '2023-03-15');
INSERT INTO works (staff_id, branch_id, start_date) VALUES (3, 2, '2024-02-01');
INSERT INTO works (staff_id, branch_id, start_date) VALUES (4, 1, '2024-06-10');
INSERT INTO works (staff_id, branch_id, start_date) VALUES (5, 2, '2025-01-20');
INSERT INTO works (staff_id, branch_id, start_date) VALUES (6, 1, '2025-04-05');

INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Flour', 'kg', 4.00, 120.00, 50.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Sugar', 'kg', 3.50, 80.00, 30.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Brown Sugar', 'kg', 6.00, 12.00, 20.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Butter', 'kg', 28.00, 35.00, 15.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Eggs', 'piece', 0.60, 300.00, 100.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Milk', 'liter', 6.50, 8.00, 10.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Chocolate Chips', 'kg', 32.00, 25.00, 10.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Cocoa Powder', 'kg', 45.00, 4.50, 5.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Vanilla', 'liter', 60.00, 3.00, 1.00, 1);
INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) VALUES ('Walnuts', 'kg', 55.00, 6.00, 3.00, 1);


INSERT INTO Purchase_Order (order_date, supplier_id, staff_id, warehouse_id) VALUES ('2026-09-05', 1, 1, 1);
INSERT INTO Purchase_Order (order_date, supplier_id, staff_id, warehouse_id) VALUES ('2026-09-12', 2, 1, 1);
INSERT INTO Purchase_Order (order_date, supplier_id, staff_id, warehouse_id) VALUES ('2026-09-20', 3, 1, 1);
INSERT INTO Purchase_Order (order_date, supplier_id, staff_id, warehouse_id) VALUES ('2026-10-03', 4, 1, 1);
INSERT INTO Purchase_Order (order_date, supplier_id, staff_id, warehouse_id) VALUES ('2026-10-18', 1, 1, 1);
INSERT INTO Purchase_Order (order_date, supplier_id, staff_id, warehouse_id) VALUES ('2026-11-02', 3, 1, 1);
INSERT INTO Purchase_Order (order_date, supplier_id, staff_id, warehouse_id) VALUES ('2026-11-15', 2, 1, 1);
INSERT INTO Purchase_Order (order_date, supplier_id, staff_id, warehouse_id) VALUES ('2026-12-06', 4, 1, 1);

INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (1, 1, 1, 3.80, 100.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (2, 1, 2, 3.50, 60.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (2, 2, 3, 6.00, 20.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (3, 1, 4, 27.00, 30.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (3, 2, 5, 0.60, 300.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (3, 3, 6, 6.50, 20.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (4, 1, 7, 31.00, 25.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (4, 2, 8, 45.00, 10.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (5, 1, 1, 4.00, 150.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (6, 1, 4, 28.00, 25.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (6, 2, 5, 0.60, 200.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (7, 1, 2, 3.50, 80.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (7, 2, 9, 60.00, 3.00);
INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) VALUES (8, 1, 7, 32.00, 20.00);

UPDATE Purchase_Order
SET total_amount = (SELECT SUM(quantity * unit_price)
                    FROM Order_Item
                    WHERE Order_Item.order_id = Purchase_Order.order_id)
WHERE order_id > 0;
-- 5. Student B sample data
INSERT INTO Category (name, description) VALUES ('Classic Cookies', 'Traditional everyday cookies');
INSERT INTO Category (name, description) VALUES ('Filled Cookies', 'Cookies with a soft filling');
INSERT INTO Category (name, description) VALUES ('Special Cookies', 'Premium and seasonal cookies');

INSERT INTO Dough_Type (name, unit) VALUES ('Vanilla Dough', 'kg');
INSERT INTO Dough_Type (name, unit) VALUES ('Chocolate Dough', 'kg');
INSERT INTO Dough_Type (name, unit) VALUES ('Brown Sugar Dough', 'kg');

INSERT INTO Customer (name, phone, email) VALUES ('Walk-in customer', NULL, NULL);
INSERT INTO Customer (name, phone, email) VALUES ('Rana Odeh', '0590000031', 'rana@example.com');
INSERT INTO Customer (name, phone, email) VALUES ('Khaled Zaid', '0590000032', NULL);
INSERT INTO Customer (name, phone, email) VALUES ('Dana Qasem', '0590000033', 'dana@example.com');
INSERT INTO Customer (name, phone, email) VALUES ('Sami Awad', '0590000034', NULL);
INSERT INTO Customer (name, phone, email) VALUES ('Ahmad Hasan', '0590000030', 'ahmad@example.com');

INSERT INTO Product (name, description, price, category_id, dough_type_id) VALUES ('Chocolate Chip Cookie', 'Vanilla cookie with chocolate chips', 5.00, 1, 1);
INSERT INTO Product (name, description, price, category_id, dough_type_id) VALUES ('Sugar Cookie', 'Simple vanilla sugar cookie', 4.00, 1, 1);
INSERT INTO Product (name, description, price, category_id, dough_type_id) VALUES ('Double Chocolate Cookie', 'Chocolate cookie with chocolate chips', 6.00, 1, 2);
INSERT INTO Product (name, description, price, category_id, dough_type_id) VALUES ('Chocolate Filled Cookie', 'Chocolate cookie with a melted center', 8.00, 2, 2);
INSERT INTO Product (name, description, price, category_id, dough_type_id) VALUES ('Walnut Cookie', 'Brown sugar cookie with walnuts', 7.00, 3, 3);
INSERT INTO Product (name, description, price, category_id, dough_type_id) VALUES ('Brown Sugar Cookie', 'Soft and chewy brown sugar cookie', 5.50, 3, 3);

INSERT INTO Production_Batch (batch_date, quantity_produced, dough_type_id, branch_id, staff_id) VALUES ('2026-10-05', 20.00, 1, 1, 6);
INSERT INTO Production_Batch (batch_date, quantity_produced, dough_type_id, branch_id, staff_id) VALUES ('2026-10-06', 15.00, 2, 1, 6);
INSERT INTO Production_Batch (batch_date, quantity_produced, dough_type_id, branch_id, staff_id) VALUES ('2026-10-20', 12.50, 3, 1, 6);
INSERT INTO Production_Batch (batch_date, quantity_produced, dough_type_id, branch_id, staff_id) VALUES ('2026-11-04', 25.00, 1, 1, 6);
INSERT INTO Production_Batch (batch_date, quantity_produced, dough_type_id, branch_id, staff_id) VALUES ('2026-11-18', 18.00, 2, 1, 2);
INSERT INTO Production_Batch (batch_date, quantity_produced, dough_type_id, branch_id, staff_id) VALUES ('2026-12-08', 16.00, 3, 1, 6);

INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (1, 1, 80, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (1, 2, 50, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (1, 3, 40, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (1, 4, 30, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (1, 5, 12, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (1, 6, 45, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (2, 1, 60, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (2, 2, 15, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (2, 3, 35, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (2, 4, 10, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (2, 5, 25, 20, '2026-12-20');
INSERT INTO stocks (branch_id, product_id, quantity, reorder_level, last_updated) VALUES (2, 6, 30, 20, '2026-12-20');

INSERT INTO Sale (sale_date, payment_method, customer_id, staff_id, branch_id) VALUES ('2026-10-07', 'Cash', 1, 4, 1);
INSERT INTO Sale (sale_date, payment_method, customer_id, staff_id, branch_id) VALUES ('2026-10-15', 'Card', 2, 5, 2);
INSERT INTO Sale (sale_date, payment_method, customer_id, staff_id, branch_id) VALUES ('2026-10-28', 'Cash', 3, 4, 1);
INSERT INTO Sale (sale_date, payment_method, customer_id, staff_id, branch_id) VALUES ('2026-11-06', 'Card', 1, 5, 2);
INSERT INTO Sale (sale_date, payment_method, customer_id, staff_id, branch_id) VALUES ('2026-11-20', 'Cash', 4, 4, 1);
INSERT INTO Sale (sale_date, payment_method, customer_id, staff_id, branch_id) VALUES ('2026-12-02', 'Card', 5, 5, 2);
INSERT INTO Sale (sale_date, payment_method, customer_id, staff_id, branch_id) VALUES ('2026-12-12', 'Cash', 2, 4, 1);
INSERT INTO Sale (sale_date, payment_method, customer_id, staff_id, branch_id) VALUES ('2026-12-19', 'Card', 4, 5, 2);

INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (1, 1, 1, 5.00, 6);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (1, 2, 2, 4.00, 4);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (2, 1, 3, 6.00, 5);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (3, 1, 4, 8.00, 3);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (3, 2, 1, 5.00, 2);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (4, 1, 5, 7.00, 4);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (4, 2, 6, 5.50, 4);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (5, 1, 2, 4.00, 10);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (6, 1, 1, 5.00, 12);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (6, 2, 3, 6.00, 6);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (6, 3, 4, 8.00, 2);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (7, 1, 6, 5.50, 5);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (8, 1, 5, 7.00, 3);
INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) VALUES (8, 2, 1, 5.00, 5);

UPDATE Sale
SET total_amount = (SELECT SUM(quantity * unit_price)
                    FROM Sale_Item
                    WHERE Sale_Item.sale_id = Sale.sale_id)
WHERE sale_id > 0;

-- student A queries: 1,2,3,5,6,8,9,10,11,13
-- student B queries: 4,7,12,14,15,16,17,18,19,20
USE cookie_container;

-- queries4
SELECT p.name AS product, c.name AS category, st.quantity
FROM stocks st
JOIN Product p  ON p.product_id = st.product_id
JOIN Category c ON c.category_id = p.category_id
WHERE st.branch_id = 1
ORDER BY c.name, p.name;

-- queries7
SELECT c.name AS category, COUNT(*) AS number_of_products
FROM stocks st
JOIN Product p  ON p.product_id = st.product_id
JOIN Category c ON c.category_id = p.category_id
WHERE st.branch_id = 1
GROUP BY c.category_id, c.name
ORDER BY number_of_products DESC, c.name;

-- queries12
SELECT pb.batch_id, pb.batch_date, d.name AS dough_type,
       pb.quantity_produced, d.unit, s.name AS staff_member
FROM Production_Batch pb
JOIN Dough_Type d ON d.dough_type_id = pb.dough_type_id
JOIN Staff s      ON s.staff_id = pb.staff_id
WHERE pb.batch_date BETWEEN '2026-10-01' AND '2026-12-31'
ORDER BY pb.batch_date;

-- queries14
SELECT s.staff_id, s.name,
       CASE
         WHEN SUM(sa.total_amount) IS NOT NULL THEN SUM(sa.total_amount)
         ELSE 0
       END AS total_sales
FROM Staff s
LEFT OUTER JOIN Sale sa ON sa.staff_id = s.staff_id
                       AND sa.sale_date BETWEEN '2026-12-01' AND '2026-12-31'
GROUP BY s.staff_id, s.name
ORDER BY total_sales DESC, s.name;

-- queries15
SELECT b.name AS branch, AVG(sa.total_amount) AS average_sale
FROM Sale sa
JOIN Branch b ON b.branch_id = sa.branch_id
WHERE sa.sale_date BETWEEN '2026-10-01' AND '2026-12-31'
GROUP BY b.branch_id, b.name;

-- queries16
SELECT b.name AS branch, SUM(sa.total_amount) AS total_sales
FROM Sale sa
JOIN Branch b ON b.branch_id = sa.branch_id
WHERE sa.sale_date BETWEEN '2026-10-01' AND '2026-12-31'
GROUP BY b.branch_id, b.name
ORDER BY total_sales DESC;

-- queries17
SELECT c.name AS category, SUM(si.quantity) AS products_sold
FROM Sale sa
JOIN Sale_Item si ON si.sale_id = sa.sale_id
JOIN Product p    ON p.product_id = si.product_id
JOIN Category c   ON c.category_id = p.category_id
WHERE sa.sale_date BETWEEN '2026-10-01' AND '2026-12-31'
GROUP BY c.category_id, c.name
ORDER BY products_sold DESC;

-- queries18
WITH product_sales AS
     (SELECT sa.branch_id, si.product_id, SUM(si.quantity) AS quantity_sold
      FROM Sale sa
      JOIN Sale_Item si ON si.sale_id = sa.sale_id
      GROUP BY sa.branch_id, si.product_id)
SELECT b.name AS branch, p.name AS product, ps.quantity_sold
FROM product_sales ps
JOIN Branch b  ON b.branch_id = ps.branch_id
JOIN Product p ON p.product_id = ps.product_id
WHERE (SELECT COUNT(*)
       FROM product_sales other
       WHERE other.branch_id = ps.branch_id
         AND other.quantity_sold > ps.quantity_sold) < 5
ORDER BY b.branch_id, ps.quantity_sold DESC, p.name;

-- queries19
WITH staff_total AS
     (SELECT s.staff_id,
             CASE
               WHEN SUM(sa.total_amount) IS NOT NULL THEN SUM(sa.total_amount)
               ELSE 0
             END AS total
      FROM Staff s
      LEFT OUTER JOIN Sale sa ON sa.staff_id = s.staff_id
      GROUP BY s.staff_id)
SELECT s.staff_id, s.name, SUM(sa.total_amount) AS total_sales
FROM Staff s
JOIN Sale sa ON sa.staff_id = s.staff_id
GROUP BY s.staff_id, s.name
HAVING SUM(sa.total_amount) > (SELECT AVG(total) FROM staff_total)
ORDER BY total_sales DESC;

-- queries20
SELECT p.product_id, p.name AS product
FROM Product p
WHERE NOT EXISTS (SELECT *
                  FROM Sale sa
                  JOIN Sale_Item si ON si.sale_id = sa.sale_id
                  WHERE si.product_id = p.product_id
                    AND sa.branch_id = 1)
ORDER BY p.name;