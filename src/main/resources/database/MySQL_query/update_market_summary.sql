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
)
VALUES (
    1,
    (SELECT COUNT(DISTINCT symbol) FROM symbol_info),
    (SELECT COUNT(*) FROM symbol_info si
        JOIN symbol_info_filters f_lot ON f_lot.symbol_id = si.id AND f_lot.filterType = 'LOT_SIZE'
        JOIN symbol_info_filters f_notional ON f_notional.symbol_id = si.id AND f_notional.filterType = 'NOTIONAL'
        WHERE si.status = 'TRADING'
            AND f_lot.minQty >= 0.001
            AND f_lot.stepSize >= 0.000001
            AND f_notional.minNotional >= 0.5),
    (SELECT COUNT(DISTINCT symbol) FROM klines WHERE DATE(created_at) = CURDATE()),
    (SELECT COUNT(*) 
    FROM (
        SELECT symbol
        FROM klines
        GROUP BY symbol
        HAVING COUNT(DISTINCT DATE(FROM_UNIXTIME(open_time / 1000))) >= DATEDIFF(CURDATE(), '2025-01-01')
    ) AS full_symbols),
    NOW(),
    (SELECT ROUND(AVG(volume), 8) FROM klines WHERE FROM_UNIXTIME(open_time / 1000) >= NOW() - INTERVAL 1 DAY),
    (SELECT symbol FROM klines WHERE FROM_UNIXTIME(open_time / 1000) >= NOW() - INTERVAL 1 DAY GROUP BY symbol ORDER BY SUM(volume) DESC LIMIT 1),
    (SELECT SUM(volume) FROM klines WHERE symbol = (
        SELECT symbol FROM klines WHERE FROM_UNIXTIME(open_time / 1000) >= NOW() - INTERVAL 1 DAY
        GROUP BY symbol ORDER BY SUM(volume) DESC LIMIT 1
    ) AND FROM_UNIXTIME(open_time / 1000) >= NOW() - INTERVAL 1 DAY),
    (SELECT COUNT(*)
	FROM tickers t
	WHERE NOT EXISTS (
		SELECT 1 FROM klines k WHERE k.symbol = t.symbol
	))
)
ON DUPLICATE KEY UPDATE
    total_symbols = VALUES(total_symbols),
    liquid_symbols = VALUES(liquid_symbols),
    updated_symbols = VALUES(updated_symbols),
    full_history_symbols = VALUES(full_history_symbols),
    last_updated = VALUES(last_updated),
    avg_volume_24h = VALUES(avg_volume_24h),
    top_symbol = VALUES(top_symbol),
    top_symbol_volume = VALUES(top_symbol_volume),
    symbols_without_klines = VALUES(symbols_without_klines);
