SELECT 
    p.name AS portfolio_name,
    p.symbol
FROM portfolio p
WHERE p.name = ?
ORDER BY p.symbol;
