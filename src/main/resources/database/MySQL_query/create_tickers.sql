CREATE TABLE IF NOT EXISTS tickers (
    symbol VARCHAR(20) PRIMARY KEY,
    price_change DECIMAL(20,8),
    price_change_percent DECIMAL(20,8),
    weighted_avg_price DECIMAL(20,8),
    open_price DECIMAL(20,8),
    high_price DECIMAL(20,8),
    low_price DECIMAL(20,8),
    last_price DECIMAL(20,8),
    volume DECIMAL(30,10),         -- увеличено
    quote_volume DECIMAL(30,10),   -- увеличено
    open_time BIGINT,
    close_time BIGINT,
    first_id INT,
    last_id INT,
    trade_count INT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
