CREATE TABLE IF NOT EXISTS products (
    product_id INTEGER PRIMARY KEY,
    title VARCHAR(100),
    description VARCHAR(200),
    price VARCHAR(10),
    discount VARCHAR(10),
    discounted_price VARCHAR(10)
);
