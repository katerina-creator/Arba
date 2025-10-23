SELECT MAX(open_time) AS last_open_time
FROM klines
WHERE symbol = ?;
