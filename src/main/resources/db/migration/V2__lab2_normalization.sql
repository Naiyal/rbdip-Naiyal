
-- ЛР2: Нормализация схемы базы данных

CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    address VARCHAR(500),
    phone VARCHAR(50)
);

INSERT INTO customers (full_name, address, phone)
SELECT DISTINCT
    customer_full_name,
    customer_address,
    customer_phone
FROM orders;

ALTER TABLE orders
    ADD COLUMN customer_id BIGINT;

UPDATE orders o
SET customer_id = c.id
FROM customers c
WHERE o.customer_full_name = c.full_name
  AND o.customer_address IS NOT DISTINCT FROM c.address
  AND o.customer_phone IS NOT DISTINCT FROM c.phone;

ALTER TABLE orders
    ALTER COLUMN customer_id SET NOT NULL,
    ADD CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id);

ALTER TABLE orders
    DROP COLUMN customer_full_name,
    DROP COLUMN customer_address,
    DROP COLUMN customer_phone;

-- Нормализация order_items

INSERT INTO products (name, price)
SELECT DISTINCT oi.product_name, oi.product_price
FROM order_items oi
WHERE NOT EXISTS (
    SELECT 1
    FROM products p
    WHERE p.name = oi.product_name
      AND p.price = oi.product_price
);

ALTER TABLE order_items
    ADD COLUMN product_id BIGINT;

UPDATE order_items oi
SET product_id = (
    SELECT MIN(p.id)
    FROM products p
    WHERE p.name = oi.product_name
      AND p.price = oi.product_price
);

ALTER TABLE order_items
    ALTER COLUMN product_id SET NOT NULL,
    ADD CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products(id);

ALTER TABLE order_items
    DROP COLUMN product_name,
    DROP COLUMN product_price;
