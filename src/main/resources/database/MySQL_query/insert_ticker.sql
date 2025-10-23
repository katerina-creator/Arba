INSERT INTO tickers (
    symbol, price_change, price_change_percent, weighted_avg_price, open_price,
    high_price, low_price, last_price, volume, quote_volume,
    open_time, close_time, first_id, last_id, trade_count
) VALUES (
    ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
)
ON DUPLICATE KEY UPDATE
    price_change = VALUES(price_change),
    price_change_percent = VALUES(price_change_percent),
    weighted_avg_price = VALUES(weighted_avg_price),
    open_price = VALUES(open_price),
    high_price = VALUES(high_price),
    low_price = VALUES(low_price),
    last_price = VALUES(last_price),
    volume = VALUES(volume),
    quote_volume = VALUES(quote_volume),
    open_time = VALUES(open_time),
    close_time = VALUES(close_time),
    first_id = VALUES(first_id),
    last_id = VALUES(last_id),
    trade_count = VALUES(trade_count),
    updated_at = CURRENT_TIMESTAMP;
