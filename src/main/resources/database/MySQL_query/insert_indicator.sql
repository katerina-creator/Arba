INSERT INTO indicators (
    symbol, timeframe, close_time,
    sma_20, sma_50, rsi_14, macd, macd_signal,
    bb_upper, bb_middle, bb_lower,
    atr_14, diff_percent
)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
ON DUPLICATE KEY UPDATE
    sma_20 = VALUES(sma_20),
    sma_50 = VALUES(sma_50),
    rsi_14 = VALUES(rsi_14),
    macd = VALUES(macd),
    macd_signal = VALUES(macd_signal),
    bb_upper = VALUES(bb_upper),
    bb_middle = VALUES(bb_middle),
    bb_lower = VALUES(bb_lower),
    atr_14 = VALUES(atr_14),
    diff_percent = VALUES(diff_percent);

