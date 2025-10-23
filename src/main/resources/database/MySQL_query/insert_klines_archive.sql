INSERT IGNORE INTO klines_archive (
    symbol, open_time, open_price, high_price, low_price, close_price,
    volume, close_time, quote_volume, trade_count,
    taker_buy_base_volume, taker_buy_quote_volume, created_at
)
SELECT * FROM (
  SELECT
      symbol, open_time, open_price, high_price, low_price, close_price,
      volume, close_time, quote_volume, trade_count,
      taker_buy_base_volume, taker_buy_quote_volume, created_at
  FROM klines
  WHERE symbol = ?
    AND open_time < ?
  ORDER BY open_time ASC
  LIMIT 1000
  FOR UPDATE
) AS limited;

