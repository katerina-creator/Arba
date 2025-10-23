CREATE TABLE indicators (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    timeframe ENUM('1m', '5m', '15m', '1h', '1d') NOT NULL,
    close_time BIGINT NOT NULL,

    sma_20 DOUBLE,
    sma_50 DOUBLE,
    rsi_14 DOUBLE,
    macd DOUBLE,
    macd_signal DOUBLE,
    bb_upper DOUBLE,
    bb_middle DOUBLE,
    bb_lower DOUBLE,
    atr_14 DOUBLE,
    diff_percent DOUBLE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(symbol, timeframe, close_time)
);
