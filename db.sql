CREATE TABLE users (
    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL,
    email TEXT NOT NULL,
    password TEXT NOT NULL,
    role TEXT NOT NULL UNIQUE,
    active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1)),
    created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
);


CREATE TABLE products (
    product_id INTEGER PRIMARY KEY AUTOINCREMENT,
    product_name TEXT NOT NULL,
    category TEXT NOT NULL,
    color TEXT NOT NULL,
    price REAL NOT NULL CHECK (price >= 0),
    stock INTEGER NOT NULL CHECK (stock >= 0),
    image TEXT,
    max_stock INTEGER NOT NULL,
    min_stock INTEGER NOT NULL DEFAULT 0,
    discount INTEGER NOT NULL DEFAULT 0,
    active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1)),
    created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (max_stock >= min_stock) -- Restricción lógica de stock
);

CREATE TABLE sales (
    sale_id INTEGER PRIMARY KEY AUTOINCREMENT,
    amount_payed REAL NOT NULL CHECK (amount_payed >= 0),
    method TEXT NOT NULL,
    seller INTEGER NOT NULL,
    created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (method) REFERENCES payment_methods(method_id),
    FOREIGN KEY (seller) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE sale_items (
    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
    sale_id INTEGER NOT NULL, -- Añadido para poder asociar el ítem a una venta
    product INTEGER NOT NULL,
    price REAL NOT NULL CHECK (price >= 0),
    discount INTEGER NOT NULL,
    total REAL NOT NULL CHECK (total >= 0),
    product_name TEXT NOT NULL, -- Excelente idea duplicar el nombre por si el producto cambia en el futuro
    FOREIGN KEY (sale_id) REFERENCES sales(sale_id) ON DELETE CASCADE,
    FOREIGN KEY (product) REFERENCES products(product_id) ON DELETE SET NULL
);