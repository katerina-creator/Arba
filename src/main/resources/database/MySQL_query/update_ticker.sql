UPDATE tickers SET
    price_change = ?,
    price_change_percent = ?,
    weighted_avg_price = ?,
    open_price = ?,
    high_price = ?,
    low_price = ?,
    last_price = ?,
    volume = ?,
    quote_volume = ?,
    open_time = ?,
    close_time = ?,
    first_id = ?,
    last_id = ?,
    trade_count = ?,        -- исправлено!
    updated_at = CURRENT_TIMESTAMP
WHERE symbol = ?;
