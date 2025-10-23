SELECT 
    si.history_updated_at
FROM 
    symbol_info si
WHERE si.symbol = ?;