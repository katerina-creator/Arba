DROP TABLE IF EXISTS klines;

CREATE TABLE klines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    open_time BIGINT NOT NULL,
    open_price DECIMAL(18,8),
    high_price DECIMAL(18,8),
    low_price DECIMAL(18,8),
    close_price DECIMAL(18,8),
    volume DECIMAL(20,8),
    close_time BIGINT,
    quote_volume DECIMAL(20,8),
    trade_count INT,
    taker_buy_base_volume DECIMAL(20,8),
    taker_buy_quote_volume DECIMAL(20,8),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uniq_symbol_time (symbol, open_time)
);
CREATE INDEX idx_klines_created_at ON klines(created_at);
CREATE INDEX idx_symbol_opentime_desc ON klines(symbol, open_time DESC);

DROP TABLE IF EXISTS klines_archive;

CREATE TABLE klines_archive (
    symbol VARCHAR(20) NOT NULL,
    open_time BIGINT NOT NULL,
    open_price DECIMAL(18,8),
    high_price DECIMAL(18,8),
    low_price DECIMAL(18,8),
    close_price DECIMAL(18,8),
    volume DECIMAL(20,8),
    close_time BIGINT,
    quote_volume DECIMAL(20,8),
    trade_count INT,
    taker_buy_base_volume DECIMAL(20,8),
    taker_buy_quote_volume DECIMAL(20,8),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uniq_symbol_time (symbol, open_time),
    INDEX idx_symbol_opentime_desc (symbol, open_time DESC),
    INDEX idx_created_at (created_at)
);


