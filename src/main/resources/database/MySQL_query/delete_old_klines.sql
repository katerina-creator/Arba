DELETE FROM klines
WHERE symbol = ? AND open_time < ?
LIMIT 1000; 

