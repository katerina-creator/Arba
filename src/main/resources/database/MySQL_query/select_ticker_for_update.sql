SELECT 
    t.symbol, t.price_change, t.price_change_percent, t.weighted_avg_price,
    t.open_price, t.high_price, t.low_price, t.last_price,
    t.volume, t.quote_volume, t.open_time, t.close_time,
    t.first_id, t.last_id, t.trade_count, t.updated_at,

    i.sma_20, i.sma_50, i.rsi_14, i.macd, i.macd_signal,
    i.bb_upper, i.bb_middle, i.bb_lower,
    i.atr_14, i.diff_percent

FROM tickers t

LEFT JOIN (
    SELECT i1.*
    FROM indicators i1
    INNER JOIN (
        SELECT symbol, MAX(close_time) AS max_time
        FROM indicators
        WHERE timeframe = '1m'
        GROUP BY symbol
    ) latest
    ON i1.symbol = latest.symbol AND i1.close_time = latest.max_time AND i1.timeframe = '1m'
) i ON t.symbol = i.symbol

WHERE t.symbol IN (
    SELECT symbol
    FROM (
        SELECT symbol, MAX(created_at) AS last_created
        FROM klines
        GROUP BY symbol
    ) k
    WHERE DATE(k.last_created) <> CURDATE()
)

ORDER BY t.symbol;
