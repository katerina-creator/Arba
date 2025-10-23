BEGIN TRANSACTION;
 -- Удаляем таблицы, если они существуют
DROP TABLE IF EXISTS symbol_info_allowed_self_trade_prevention_modes;
DROP TABLE IF EXISTS symbol_info_permission_sets;
DROP TABLE IF EXISTS symbol_info_permissions;
DROP TABLE IF EXISTS symbol_info_filters;
DROP TABLE IF EXISTS symbol_info_order_types;
DROP TABLE IF EXISTS symbol_info;

-- Создаем таблицы заново
CREATE TABLE symbol_info (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    symbol TEXT NOT NULL,
    status TEXT,
    baseAsset TEXT,
    baseAssetPrecision INTEGER,
    quoteAsset TEXT,
    quoteAssetPrecision INTEGER,
    icebergAllowed BOOLEAN,
    ocoAllowed BOOLEAN,
    isSpotTradingAllowed BOOLEAN,
    isMarginTradingAllowed BOOLEAN,
    defaultSelfTradePreventionMode TEXT
);

CREATE TABLE symbol_info_order_types (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    symbol_id INTEGER,
    orderType TEXT,
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id)
);

CREATE TABLE symbol_info_filters (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    symbol_id INTEGER,
    filterType REAL,
    minPrice REAL,
    maxPrice REAL,
    tickSize REAL,
    minQty REAL,
    maxQty REAL,
    stepSize REAL,
    minNotional REAL,
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id)
);

CREATE TABLE symbol_info_permissions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    symbol_id INTEGER,
    permission TEXT,
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id)
);

CREATE TABLE symbol_info_permission_sets (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    symbol_id INTEGER,
    permissionSet TEXT,
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id)
);

CREATE TABLE symbol_info_allowed_self_trade_prevention_modes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    symbol_id INTEGER,
    preventionMode TEXT,
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id)
);

COMMIT;