CREATE TABLE IF NOT EXISTS orders (
    order_id     VARCHAR(36)    PRIMARY KEY,
    customer_id  VARCHAR(100)   NOT NULL,
    status       VARCHAR(30)    NOT NULL,
    total_amount NUMERIC(10,2),
    error_reason VARCHAR(255),
    created_at   TIMESTAMPTZ    NOT NULL,
    updated_at   TIMESTAMPTZ
);
