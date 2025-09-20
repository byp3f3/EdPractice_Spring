-- Создание таблицы roles
CREATE TABLE roles (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL
);
-- Создание таблицы users
CREATE TABLE users (
    id BIGINT PRIMARY KEY,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    email VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    password VARCHAR(255) NOT NULL,
    role_id BIGINT,
    FOREIGN KEY (role_id) REFERENCES roles(id)
);
-- Создание таблицы categories
CREATE TABLE categories (
    id BIGINT PRIMARY KEY,
    description VARCHAR(1000),
    name VARCHAR(100) NOT NULL
);
-- Создание таблицы products
CREATE TABLE products (
    id BIGINT PRIMARY KEY,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    description VARCHAR(1000),
    name VARCHAR(255) NOT NULL,
    price NUMERIC NOT NULL,
    stock_quantity INTEGER,
    category_id BIGINT,
    updated_at TIMESTAMP WITHOUT TIME ZONE,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);
-- Создание таблицы product_attributes
CREATE TABLE product_attributes (
    id BIGINT PRIMARY KEY,
    attribute_name VARCHAR(100) NOT NULL,
    attribute_value VARCHAR(255),
    product_id BIGINT NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id)
);
-- Создание таблицы product_images
CREATE TABLE product_images (
    id BIGINT PRIMARY KEY,
    image_path VARCHAR(255) NOT NULL,
    is_main BOOLEAN,
    product_id BIGINT NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id)
);
-- Создание таблицы carts
CREATE TABLE carts (
    id BIGINT PRIMARY KEY,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    user_id BIGINT,
    updated_at TIMESTAMP WITHOUT TIME ZONE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
-- Создание таблицы cart_items
CREATE TABLE cart_items (
    id BIGINT PRIMARY KEY,
    quantity INTEGER NOT NULL,
    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    FOREIGN KEY (cart_id) REFERENCES carts(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);
-- Создание таблицы orders
CREATE TABLE orders (
    id BIGINT PRIMARY KEY,
    address VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    phone VARCHAR(20) NOT NULL,
    status VARCHAR(255) NOT NULL,
    total_amount NUMERIC NOT NULL,
    user_id BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
-- Создание таблицы order_items
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY,
    price NUMERIC NOT NULL,
    quantity INTEGER NOT NULL,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
