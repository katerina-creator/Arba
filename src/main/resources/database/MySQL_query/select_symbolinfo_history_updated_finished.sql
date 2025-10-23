SELECT 
    si.symbol,
    si.status
FROM 
    symbol_info si
WHERE 
    DATE(si.history_updated_at) = CURDATE();