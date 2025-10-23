SELECT 'Дата обновления' AS параметр, DATE_FORMAT(last_updated, '%Y-%m-%d %H:%i:%s')  AS значение  
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)

UNION ALL
SELECT '' AS параметр, '' AS значение  -- 🟨 пустая строка-разделитель

UNION ALL

SELECT 'Всего валютных пар' , total_symbols  
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)

UNION ALL
SELECT 'Ликвидных', liquid_symbols 
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)

UNION ALL
SELECT 'Тикеров от биржи', COUNT(*) 
FROM tickers

UNION ALL
SELECT '' AS параметр, '' AS значение  -- 🟨 пустая строка-разделительmarket_summary

UNION ALL
SELECT 'С полной историей', full_history_symbols       
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)

UNION ALL
SELECT 'Обновлено сегодня', updated_symbols           
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)

UNION ALL
SELECT 'Без истории', symbols_without_klines     
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)

UNION ALL
SELECT '' AS параметр, '' AS значение  -- 🟨 пустая строка-разделитель

UNION ALL
SELECT 'Ср. объём за 24ч', avg_volume_24h             
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)

UNION ALL
SELECT 'Топ по объёму', top_symbol                 
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)

UNION ALL
SELECT 'Объём топа', top_symbol_volume          
FROM market_summary 
WHERE id = (SELECT MAX(id) FROM market_summary)
