SELECT 
    -- Filter columns from symbol_info_filters table
	s.filterType as filterType,
    ROUND(s.minPrice) as minPrice,
    ROUND(s.maxPrice) as maxPrice,
    ROUND(s.tickSize) as tickSize,
    ROUND(s.minQty) as minQty,
    ROUND(s.maxQty) as maxQty,
    ROUND(s.stepSize) as stepSize,
    ROUND(s.minNotional) as minNotional
	
FROM symbol_info_filters s
WHERE s.symbol_id = ?