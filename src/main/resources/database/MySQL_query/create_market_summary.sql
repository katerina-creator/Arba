DROP TABLE IF EXISTS market_summary;

CREATE TABLE market_summary (
    id INT PRIMARY KEY AUTO_INCREMENT,
    
    total_symbols INT NOT NULL,                    -- всего валютных пар
    liquid_symbols INT NOT NULL,                   -- количество ликвидных валютных пар
    updated_symbols INT NOT NULL,                  -- обновлённых сегодня
    full_history_symbols INT NOT NULL,             -- с полной историей с начала года
    last_updated DATETIME NOT NULL,                -- время последнего пересчёта/обновления    
    avg_volume_24h DECIMAL(20,8),                  -- средний объем за 24ч по всем парам
    top_symbol VARCHAR(50),                        -- тикер с самым высоким объемом
    top_symbol_volume DECIMAL(20,8),               -- его объем
					-- символы с ошибками загрузки
    symbols_without_klines INT DEFAULT 0          -- тикеры без исторических данных
);

INSERT INTO market_summary (
    id,
    total_symbols,
    liquid_symbols,
    updated_symbols,
    full_history_symbols,
    last_updated,
    avg_volume_24h,
    top_symbol,
    top_symbol_volume,
    symbols_without_klines
) VALUES (
    1,
    0,  -- total_symbols
    0,  -- liquid_symbols
    0,  -- updated_symbols
    0,  -- full_history_symbols
    NOW(),  -- last_updated
    0.0,  -- avg_volume_24h
    '',   -- top_symbol
    0.0,  -- top_symbol_volume
    0  -- symbols_without_klines
);

