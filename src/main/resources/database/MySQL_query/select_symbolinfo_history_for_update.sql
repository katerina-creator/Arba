SELECT 
    si.symbol,
    si.status
FROM 
    symbol_info si
JOIN symbol_info_filters f_lot ON f_lot.symbol_id = si.id AND f_lot.filterType = 'LOT_SIZE'
JOIN symbol_info_filters f_notional ON f_notional.symbol_id = si.id AND f_notional.filterType = 'NOTIONAL'
WHERE si.status = 'TRADING'
  AND f_lot.minQty >= 0.001
  AND f_lot.stepSize >= 0.000001
  AND f_notional.minNotional >= 0.5
  AND DATE(si.history_updated_at) IS NULL OR DATE(si.history_updated_at) < CURDATE();