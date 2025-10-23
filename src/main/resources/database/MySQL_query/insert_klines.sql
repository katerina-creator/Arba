INSERT IGNORE INTO klines (
    symbol,
    open_time,
    open_price,
    high_price,
    low_price,
    close_price,
    volume,
    close_time,
    quote_volume,
    trade_count,
    taker_buy_base_volume,
    taker_buy_quote_volume
) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

