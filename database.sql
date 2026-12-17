PRAGMA foreign_keys = ON;

-- 1. Products table
CREATE TABLE IF NOT EXISTS products (
    product_id INTEGER PRIMARY KEY,
    product_name TEXT NOT NULL,
    price REAL NOT NULL,
    stock INTEGER NOT NULL
);

-- 2. Customers table
CREATE TABLE IF NOT EXISTS customers (
    customer_id INTEGER PRIMARY KEY,
    customer_name TEXT NOT NULL,
    category TEXT NOT NULL
);

-- 3. Bills table
CREATE TABLE IF NOT EXISTS bills (
    bill_id INTEGER PRIMARY KEY,
    customer_id INTEGER NOT NULL,
    subtotal REAL NOT NULL,
    customer_discount REAL NOT NULL,
    coupon_discount REAL NOT NULL,
    final_amount REAL NOT NULL,
    bill_date TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

-- 4. Bill items table
CREATE TABLE IF NOT EXISTS bill_items (
    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
    bill_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price REAL NOT NULL,
    line_total REAL NOT NULL,
    FOREIGN KEY (bill_id) REFERENCES bills(bill_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- 5. Payments table
CREATE TABLE IF NOT EXISTS payments (
    payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
    bill_id INTEGER NOT NULL,
    payment_method TEXT NOT NULL,
    payment_fee REAL NOT NULL,
    amount_paid REAL NOT NULL,
    payment_status TEXT NOT NULL,
    FOREIGN KEY (bill_id) REFERENCES bills(bill_id)
);

-- Insert initial products
INSERT OR IGNORE INTO products
(product_id, product_name, price, stock)
VALUES
(101, 'Keyboard', 1200, 5),
(102, 'Mouse', 600, 10),
(103, 'Headphones', 2000, 4);