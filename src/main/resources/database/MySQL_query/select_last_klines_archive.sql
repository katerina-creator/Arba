SELECT MAX(open_time)
FROM klines_archive
WHERE symbol = ?;
