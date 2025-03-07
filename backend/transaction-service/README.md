transaction-service/
│── src/main/java/com/transaction/transaction-service/
│ ├── controller/ # Handles HTTP requests
│ ├── model/ # MongoDB document models
│ ├── dto/ # Data Transfer Objects
│ ├── exception/ # Custom exceptions
│ ├── mapper/ # Converts between DTO and model
│ ├── repository/ # MongoDB repositories
│ ├── service/ # Business logic
│ ├── response/ # Standard API responses
│ ├── TransactionServiceApplication.java


## DATABASE
```SQL
-- Transaction table
CREATE TABLE transactions (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    chapter_id UUID REFERENCES chapters(id) NULL,  -- NULL nếu là mua premium
    amount DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(50) CHECK (payment_status IN ('PENDING', 'SUCCESS', 'FAILED')),
    payment_method VARCHAR(50) CHECK (payment_method IN ('ZALOPAY', 'VNPAY', 'MOMO')),
    created_at TIMESTAMP DEFAULT now()
);

-- User purchase table
CREATE TABLE user_purchases (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    chapter_id UUID REFERENCES chapters(id),
    purchased_at TIMESTAMP DEFAULT now()
);
```

