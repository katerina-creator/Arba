
-- Удаляем таблицы, если они существуют
DROP TABLE IF EXISTS symbol_info_allowed_self_trade_prevention_modes;
DROP TABLE IF EXISTS symbol_info_permission_sets;
DROP TABLE IF EXISTS symbol_info_permissions;
DROP TABLE IF EXISTS symbol_info_filters;
DROP TABLE IF EXISTS symbol_info_order_types;
DROP TABLE IF EXISTS symbol_info;

-- Создаем таблицы заново
CREATE TABLE symbol_info (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(50) NOT NULL,
    status VARCHAR(50),
    baseAsset VARCHAR(50),
    baseAssetPrecision INT,
    quoteAsset VARCHAR(50),
    quoteAssetPrecision INT,
    icebergAllowed BOOLEAN,
    ocoAllowed BOOLEAN,
    isSpotTradingAllowed BOOLEAN,
    isMarginTradingAllowed BOOLEAN,
    defaultSelfTradePreventionMode VARCHAR(50)
);

CREATE TABLE symbol_info_order_types (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol_id INT,
    orderType VARCHAR(50),
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id) ON DELETE CASCADE
);

CREATE TABLE symbol_info_filters (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol_id INT,
    filterType VARCHAR(50),
    minPrice DECIMAL(18,8),
    maxPrice DECIMAL(18,8),
    tickSize DECIMAL(18,8),
    minQty DECIMAL(18,8),
    maxQty DECIMAL(30,15),
    stepSize DECIMAL(18,8),
    minNotional DECIMAL(18,8),
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id) ON DELETE CASCADE
);

CREATE TABLE symbol_info_permissions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol_id INT,
    permission VARCHAR(50),
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id) ON DELETE CASCADE
);

CREATE TABLE symbol_info_permission_sets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol_id INT,
    permissionSet VARCHAR(50),
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id) ON DELETE CASCADE
);

CREATE TABLE symbol_info_allowed_self_trade_prevention_modes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol_id INT,
    preventionMode VARCHAR(50),
    FOREIGN KEY (symbol_id) REFERENCES symbol_info(id) ON DELETE CASCADE
);


