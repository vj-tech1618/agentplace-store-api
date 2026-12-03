CREATE TABLE products (
    id VARCHAR(7) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity >= 0)
);

CREATE TABLE store_orders (
    id VARCHAR(7) PRIMARY KEY,
    status VARCHAR(20) NOT NULL CHECK (
        status IN ('PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED')
    )
);