SELECT 
	s.filterType as filterType,
    ROUND(s.minPrice, 15) as minPrice,
    ROUND(s.maxPrice, 15) as maxPrice,
    ROUND(s.tickSize, 15) as tickSize,
    ROUND(s.minQty, 15) as minQty,
    ROUND(s.maxQty, 30) as maxQty,
    ROUND(s.stepSize, 15) as stepSize,
    ROUND(s.minNotional, 15) as minNotional
	
FROM symbol_info_filters s
WHERE s.symbol_id = ?
