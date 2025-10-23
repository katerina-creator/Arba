-- Создаём временную таблицу
CREATE TEMPORARY TABLE temp_moved_rows AS
SELECT
    symbol, open_time, open_price, high_price, low_price, close_price,
    volume, close_time, quote_volume, trade_count,
    taker_buy_base_volume, taker_buy_quote_volume, created_at
FROM klines
WHERE symbol = ?
  AND open_time < ?
ORDER BY open_time ASC
LIMIT 1000
;

-- Вставляем в архив
INSERT IGNORE INTO klines_archive (
    symbol, open_time, open_price, high_price, low_price, close_price,
    volume, close_time, quote_volume, trade_count,
    taker_buy_base_volume, taker_buy_quote_volume, created_at
)
SELECT * FROM temp_moved_rows;

-- Удаляем из оригинала
DELETE FROM klines
WHERE (symbol, open_time) IN (
    SELECT symbol, open_time FROM temp_moved_rows
);

-- Удаляем временную таблицу
DROP TEMPORARY TABLE temp_moved_rows;

