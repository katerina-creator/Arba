 SELECT 
    COUNT(DISTINCT DATE(FROM_UNIXTIME(open_time / 1000))) AS days_count
FROM 
    klines
WHERE symbol = ?;
