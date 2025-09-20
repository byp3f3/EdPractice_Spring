# ER Diagram - FlowerRoom

```mermaid
erDiagram
    ROLES ||--o{ USERS : has
    USERS ||--|| CARTS : has
    USERS ||--o{ ORDERS : places
    CATEGORIES ||--o{ PRODUCTS : contains
    PRODUCTS ||--o{ PRODUCT_IMAGES : has
    PRODUCTS ||--o{ PRODUCT_ATTRIBUTES : has
    CARTS ||--o{ CART_ITEMS : contains
    PRODUCTS ||--o{ CART_ITEMS : added_to
    ORDERS ||--o{ ORDER_ITEMS : contains
    PRODUCTS ||--o{ ORDER_ITEMS : ordered

    ROLES {
        int id PK
        varchar(50) name
    }

    USERS {
        int id PK
        varchar(255) email
        varchar(255) password
        varchar(100) first_name
        varchar(100) last_name
        int role_id FK
        datetime created_at
    }

    CATEGORIES {
        int id PK
        varchar(100) name
        text description
    }

    PRODUCTS {
        int id PK
        varchar(255) name
        text description
        decimal(10,2) price
        int stock_quantity
        int category_id FK
        datetime created_at
    }

    PRODUCT_IMAGES {
        int id PK
        int product_id FK
        varchar(255) image_path
        boolean is_main
    }

    PRODUCT_ATTRIBUTES {
        int id PK
        int product_id FK
        varchar(100) attribute_name
        varchar(255) attribute_value
    }

    CARTS {
        int id PK
        int user_id FK
        datetime created_at
    }

    CART_ITEMS {
        int id PK
        int cart_id FK
        int product_id FK
        int quantity
    }

    ORDERS {
        int id PK
        int user_id FK
        enum status
        decimal(10,2) total_amount
        text address
        varchar(20) phone
        datetime created_at
    }

    ORDER_ITEMS {
        int id PK
        int order_id FK
        int product_id FK
        int quantity
        decimal(10,2) price
    }
```