SELECT 
    si.id,
    si.symbol,
    si.status,
    si.baseAsset,
    si.baseAssetPrecision,
    si.quoteAsset,
    si.quoteAssetPrecision,
    si.icebergAllowed,
    si.ocoAllowed,
    si.isSpotTradingAllowed,
    si.isMarginTradingAllowed,
    si.defaultSelfTradePreventionMode
FROM 
    symbol_info si
WHERE 
    si.baseAsset = :parameter
    OR si.quoteAsset = :parameter