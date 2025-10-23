CREATE TABLE _dic_symbol_status (
    id INTEGER PRIMARY KEY AUTOINCREMENT,      -- Уникальный идентификатор записи
	status_code VARCHAR(50) NOT NULL UNIQUE,  -- Код статуса, уникальное значение
    description TEXT                   		  -- Описание статуса (опционально)
);

CREATE TABLE _dic_order_status (
    id INTEGER PRIMARY KEY AUTOINCREMENT,             -- Уникальный идентификатор записи
    status_code VARCHAR(50) NOT NULL UNIQUE,  -- Код статуса (уникальный)
    description TEXT                    -- Описание статуса
);

CREATE TABLE _dic_order_type (
    id SERIAL PRIMARY KEY,                -- Уникальный идентификатор записи
    order_type_code VARCHAR(50) NOT NULL UNIQUE,  -- Код типа ордера, уникальный
    description TEXT                      -- Описание типа ордера (опционально)
);