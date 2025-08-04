-- Initial database schema for instrument service

CREATE TABLE IF NOT EXISTS instruments (
    symbol VARCHAR(10) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    open_price DOUBLE PRECISION,
    high_price DOUBLE PRECISION,
    low_price DOUBLE PRECISION,
    price DOUBLE PRECISION,
    volume BIGINT,
    latest_trading_day DATE,
    previous_close DOUBLE PRECISION,
    change DOUBLE PRECISION,
    change_percent VARCHAR(20),
    last_updated TIMESTAMP
);

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS favorites (
    user_id BIGINT NOT NULL,
    instrument_symbol VARCHAR(10) NOT NULL,
    PRIMARY KEY (user_id, instrument_symbol),
    CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_fav_instrument FOREIGN KEY (instrument_symbol) REFERENCES instruments (symbol) ON DELETE CASCADE
);