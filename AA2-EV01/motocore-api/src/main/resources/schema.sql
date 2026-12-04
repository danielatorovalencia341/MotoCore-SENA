CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS motorcycles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    brand VARCHAR(80) NOT NULL,
    model VARCHAR(80) NOT NULL,
    model_year INT NOT NULL,
    plate VARCHAR(12) NOT NULL,
    odometer_km INT NOT NULL,
    CONSTRAINT fk_motorcycle_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_motorcycle_plate UNIQUE (plate)
);

CREATE TABLE IF NOT EXISTS maintenance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    motorcycle_id BIGINT NOT NULL,
    category VARCHAR(60) NOT NULL,
    description VARCHAR(500) NOT NULL,
    service_date DATE NOT NULL,
    odometer_km INT NOT NULL,
    cost DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_maintenance_motorcycle FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id) ON DELETE CASCADE
);
