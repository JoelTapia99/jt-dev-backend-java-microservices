BEGIN;

CREATE TABLE IF NOT EXISTS persons (
                                       id UUID PRIMARY KEY,
                                       name VARCHAR(150) NOT NULL,
    gender VARCHAR(20) NOT NULL,
    age INTEGER NOT NULL,
    identification VARCHAR(30) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NOT NULL,

    CONSTRAINT uk_persons_identification
    UNIQUE (identification),

    CONSTRAINT chk_persons_gender
    CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),

    CONSTRAINT chk_persons_age
    CHECK (age BETWEEN 0 AND 150)
    );

CREATE TABLE IF NOT EXISTS customers (
                                         id UUID PRIMARY KEY,
                                         customer_id UUID NOT NULL,
                                         password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL,

    CONSTRAINT uk_customers_customer_id
    UNIQUE (customer_id),

    CONSTRAINT fk_customers_person
    FOREIGN KEY (id)
    REFERENCES persons (id)
    );

COMMIT;