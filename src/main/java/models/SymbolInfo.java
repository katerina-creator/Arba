package main.java.models;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SymbolInfo implements Comparable<SymbolInfo> {
	
	ObservableList<Kline> klinesList = FXCollections.observableArrayList(); 
	  
	// Уникальный идентификатор торговой пары, например, "BTCUSDT"
    private String symbol;
    
    // Текущее состояние торговой пары: "TRADING": торговля разрешена.  "BREAK": торговля временно приостановлена. "HARD_STOP": торговля запрещена.
    private String status;
    
    // Базовый актив в паре, например, "BTC" для пары BTC/USDT
    private String baseAsset;
    
    // Точность базового актива, определяющая количество десятичных знаков (например, 8)
    private int baseAssetPrecision;
    
    // Котируемый актив в паре, например, "USDT" для пары BTC/USDT
    private String quoteAsset;
    
    // Точность котируемого актива, определяющая количество десятичных знаков (например, 8)
    private int quoteAssetPrecision;
    
    // Список допустимых типов ордеров для данной пары
    // Например, "LIMIT": лимитный ордер. "MARKET": рыночный ордер.
    //"STOP_LOSS_LIMIT": лимитный ордер для остановки потерь."TAKE_PROFIT_LIMIT": лимитный ордер для получения прибыли.
    private List<String> orderTypes;
    
    // Разрешено ли использование айсберговых ордеров для этой пары
    private boolean icebergAllowed;
    
    // Разрешено ли использование OCO (One Cancels Other) ордеров для этой пары
    private boolean ocoAllowed;
    
    // Разрешена ли спотовая торговля для данной пары.  Спотовая торговля — это покупка и продажа активов за наличные средства.
    private boolean isSpotTradingAllowed;
    
    // Разрешена ли маржинальная торговля для данной пары
    private boolean isMarginTradingAllowed;
    
    // Список фильтров, применимых к этой торговой паре
    // Например, ограничения по цене, количеству и т.д.
    private List<Filter> filters;
    private List<String> permissions;
    private List<List<String>> permissionSets;
    private String defaultSelfTradePreventionMode;
    private List<String> allowedSelfTradePreventionModes;
    
    public static class Filter {
    	 // Тип фильтра, например, "PRICE_FILTER", "LOT_SIZE" и т.д.
        private String filterType;

        // Минимальная цена для данного фильтра
        private Float minPrice;

        // Максимальная цена для данного фильтра
        private Float maxPrice;

        // Размер шага цены
        private Float tickSize;

        // Минимальное количество для данного фильтра
        private Float minQty;

        // Максимальное количество для данного фильтра
        private Float maxQty;

        // Размер шага для количества
        private Float stepSize;

        // Минимальное нотационное значение для данного фильтра
        private Float minNotional;
        
        public Filter(String filterType, Float minPrice, Float maxPrice, Float tickSize,
        		Float minQty, Float maxQty, Float stepSize, Float minNotional) {
	      this.filterType = filterType;
	      this.minPrice = minPrice;
	      this.maxPrice = maxPrice;
	      this.tickSize = tickSize;
	      this.minQty = minQty;
	      this.maxQty = maxQty;
	      this.stepSize = stepSize;
	      this.minNotional = minNotional;
        }
        
     // Конструктор из JSON
        public Filter(JSONObject jsonObject) {
            this.filterType = jsonObject.getString("filterType");
            this.minPrice = jsonObject.optFloatObject("minPrice", null);
            this.maxPrice = jsonObject.optFloatObject("maxPrice", null);
            this.tickSize = jsonObject.optFloatObject("tickSize", null);
            this.minQty = jsonObject.optFloatObject("minQty", null);
            this.maxQty = jsonObject.optFloatObject("maxQty", null);
            this.stepSize = jsonObject.optFloatObject("stepSize", null);
            this.minNotional = jsonObject.optFloatObject("minNotional", null);
        }

        @Override
        public String toString() {
            return "Filter{" +
                    "filterType='" + filterType + '\'' +
                    ", minPrice='" + minPrice + '\'' +
                    ", maxPrice='" + maxPrice + '\'' +
                    ", tickSize='" + tickSize + '\'' +
                    ", minQty='" + minQty + '\'' +
                    ", maxQty='" + maxQty + '\'' +
                    ", stepSize='" + stepSize + '\'' +
                    ", minNotional='" + minNotional + '\'' +
                    '}';
        }


        public String getFilterType() {
            return filterType;
        }

        public void setFilterType(String filterType) {
            this.filterType = filterType;
        }

        public Float getMinPrice() {
            return minPrice;
        }

        public void setMinPrice(Float minPrice) {
            this.minPrice = minPrice;
        }

        public Float getMaxPrice() {
            return maxPrice;
        }

        public void setMaxPrice(Float maxPrice) {
            this.maxPrice = maxPrice;
        }

        public Float getTickSize() {
            return tickSize;
        }

        public void setTickSize(Float tickSize) {
            this.tickSize = tickSize;
        }

        public Float getMinQty() {
            return minQty;
        }

        public void setMinQty(Float minQty) {
            this.minQty = minQty;
        }

        public Float getMaxQty() {
            return maxQty;
        }

        public void setMaxQty(Float maxQty) {
            this.maxQty = maxQty;
        }

        public Float getStepSize() {
            return stepSize;
        }

        public void setStepSize(Float stepSize) {
            this.stepSize = stepSize;
        }

        public Float getMinNotional() {
            return minNotional;
        }

        public void setMinNotional(Float minNotional) {
            this.minNotional = minNotional;
        }

    }
    
    public SymbolInfo() {
    }
    
	    
	public SymbolInfo(String symbol, String status, String baseAsset, int baseAssetPrecision, String quoteAsset,
                int quoteAssetPrecision, List<String> orderTypes, boolean icebergAllowed, boolean ocoAllowed,
                boolean isSpotTradingAllowed, boolean isMarginTradingAllowed, List<Filter> filters,
                List<String> permissions) {
			  this.symbol = symbol;
			  this.status = status;
			  this.baseAsset = baseAsset;
			  this.baseAssetPrecision = baseAssetPrecision;
			  this.quoteAsset = quoteAsset;
			  this.quoteAssetPrecision = quoteAssetPrecision;
			  this.orderTypes = orderTypes;
			  this.icebergAllowed = icebergAllowed;
			  this.ocoAllowed = ocoAllowed;
			  this.isSpotTradingAllowed = isSpotTradingAllowed;
			  this.isMarginTradingAllowed = isMarginTradingAllowed;
			  this.filters = filters;
			  this.permissions = permissions;
	    }	

	public SymbolInfo(String symbol, String status, String baseAsset, int baseAssetPrecision, String quoteAsset, int quoteAssetPrecision,
			boolean icebergAllowed, boolean ocoAllowed, boolean isSpotTradingAllowed, boolean isMarginTradingAllowed, String defaultSelfTradePreventionMode,
			List<Filter> filters) {
		  this.symbol = symbol;
		  this.status = status;
		  this.baseAsset = baseAsset;
		  this.baseAssetPrecision = baseAssetPrecision;
		  this.quoteAsset = quoteAsset;
		  this.quoteAssetPrecision = quoteAssetPrecision;
		  this.icebergAllowed = icebergAllowed;
		  this.ocoAllowed = ocoAllowed;
		  this.isSpotTradingAllowed = isSpotTradingAllowed;
		  this.isMarginTradingAllowed = isMarginTradingAllowed;
		  this.defaultSelfTradePreventionMode = defaultSelfTradePreventionMode;
		  
		  this.filters = filters;
	}
		
	// Конструктор из JSONObject
    public SymbolInfo(JSONObject json) {
        this.symbol = json.optString("symbol");
        this.status = json.optString("status");
        this.baseAsset = json.optString("baseAsset");
        this.baseAssetPrecision = json.optInt("baseAssetPrecision");
        this.quoteAsset = json.optString("quoteAsset");
        this.quoteAssetPrecision = json.optInt("quoteAssetPrecision");

        // Инициализация списка orderTypes
        this.orderTypes = new ArrayList<>();
        JSONArray orderTypesArray = json.optJSONArray("orderTypes");
        if (orderTypesArray != null) {
            for (int i = 0; i < orderTypesArray.length(); i++) {
                this.orderTypes.add(orderTypesArray.optString(i));
            }
        }

        this.icebergAllowed = json.optBoolean("icebergAllowed");
        this.ocoAllowed = json.optBoolean("ocoAllowed");
        this.isSpotTradingAllowed = json.optBoolean("isSpotTradingAllowed");
        this.isMarginTradingAllowed = json.optBoolean("isMarginTradingAllowed");

        // Инициализация списка filters
        this.filters = new ArrayList<>();
        JSONArray filtersArray = json.optJSONArray("filters");
        if (filtersArray != null) {
            for (int i = 0; i < filtersArray.length(); i++) {
                JSONObject filterObject = filtersArray.optJSONObject(i);
                if (filterObject != null) {
                    this.filters.add(new Filter(filterObject));
                }
            }
        }

        // Инициализация списка permissions
        this.permissions = new ArrayList<>();
        JSONArray permissionsArray = json.optJSONArray("permissions");
        if (permissionsArray != null) {
            for (int i = 0; i < permissionsArray.length(); i++) {
                this.permissions.add(permissionsArray.optString(i));
            }
        }

        // Инициализация списка permissionSets
        this.permissionSets = new ArrayList<>();
        JSONArray permissionSetsArray = json.optJSONArray("permissionSets");
        if (permissionSetsArray != null) {
            for (int i = 0; i < permissionSetsArray.length(); i++) {
                JSONArray innerArray = permissionSetsArray.optJSONArray(i);
                if (innerArray != null) {
                    List<String> innerList = new ArrayList<>();
                    for (int j = 0; j < innerArray.length(); j++) {
                        innerList.add(innerArray.optString(j));
                    }
                    this.permissionSets.add(innerList);
                }
            }
        }

        this.defaultSelfTradePreventionMode = json.optString("defaultSelfTradePreventionMode");

        // Инициализация списка allowedSelfTradePreventionModes
        this.allowedSelfTradePreventionModes = new ArrayList<>();
        JSONArray allowedSelfTradePreventionModesArray = json.optJSONArray("allowedSelfTradePreventionModes");
        if (allowedSelfTradePreventionModesArray != null) {
            for (int i = 0; i < allowedSelfTradePreventionModesArray.length(); i++) {
                this.allowedSelfTradePreventionModes.add(allowedSelfTradePreventionModesArray.optString(i));
            }
        }
    }


	@Override
    public String toString() {
        return "SymbolInfo{" +
                "symbol='" + symbol + '\'' +
                ", status='" + status + '\'' +
                ", baseAsset='" + baseAsset + '\'' +
                ", baseAssetPrecision=" + baseAssetPrecision +
                ", quoteAsset='" + quoteAsset + '\'' +
                ", quoteAssetPrecision=" + quoteAssetPrecision +
                ", orderTypes=" + orderTypes +
                ", icebergAllowed=" + icebergAllowed +
                ", ocoAllowed=" + ocoAllowed +
                ", isSpotTradingAllowed=" + isSpotTradingAllowed +
                ", isMarginTradingAllowed=" + isMarginTradingAllowed +
                ", filters=" + filters +
                ", permissions=" + permissions +
                '}';
    }
    
    @Override
    public int compareTo(SymbolInfo other) {
        return this.symbol.compareTo(other.symbol); // Сравнение по полю symbol
    }

		public String getSymbol() {
			return symbol;
		}
		
		public void setSymbol(String symbol) {
			// TODO Auto-generated method stub
			this.symbol = symbol;
		}
		
	    public String getStatus() {
	        return status;
	    }

	    public void setStatus(String status) {
	        this.status = status;
	    }

	    public String getBaseAsset() {
	        return baseAsset;
	    }

	    public void setBaseAsset(String baseAsset) {
	        this.baseAsset = baseAsset;
	    }

	    public int getBaseAssetPrecision() {
	        return baseAssetPrecision;
	    }

	    public void setBaseAssetPrecision(int baseAssetPrecision) {
	        this.baseAssetPrecision = baseAssetPrecision;
	    }

	    public String getQuoteAsset() {
	        return quoteAsset;
	    }

	    public void setQuoteAsset(String quoteAsset) {
	        this.quoteAsset = quoteAsset;
	    }

	    public int getQuoteAssetPrecision() {
	        return quoteAssetPrecision;
	    }

	    public void setQuoteAssetPrecision(int quoteAssetPrecision) {
	        this.quoteAssetPrecision = quoteAssetPrecision;
	    }

	    public List<String> getOrderTypes() {
	        return orderTypes;
	    }

	    public void setOrderTypes(List<String> orderTypes) {
	        this.orderTypes = orderTypes;
	    }

	    public boolean getIcebergAllowed() {
	        return icebergAllowed;
	    }

	    public void setIcebergAllowed(boolean icebergAllowed) {
	        this.icebergAllowed = icebergAllowed;
	    }

	    public boolean getOcoAllowed() {
	        return ocoAllowed;
	    }

	    public void setOcoAllowed(boolean ocoAllowed) {
	        this.ocoAllowed = ocoAllowed;
	    }

	    public boolean getIsSpotTradingAllowed() {
	        return isSpotTradingAllowed;
	    }

	    public void setIsSpotTradingAllowed(boolean isSpotTradingAllowed) {
	        this.isSpotTradingAllowed = isSpotTradingAllowed;
	    }

	    public boolean getIsMarginTradingAllowed() {
	        return isMarginTradingAllowed;
	    }

	    public void setIsMarginTradingAllowed(boolean isMarginTradingAllowed) {
	        this.isMarginTradingAllowed = isMarginTradingAllowed;
	    }

	    public List<Filter> getFilters() {
	        return filters;
	    }

	    public void setFilters(List<Filter> filters) {
	        this.filters = filters;
	    }


        public List<String> getPermissions() {
            return permissions;
        }

        public void setPermissions(List<String> permissions) {
            this.permissions = permissions;
        }

        public List<List<String>> getPermissionSets() {
            return permissionSets;
        }

        public void setPermissionSets(List<List<String>> permissionSets) {
            this.permissionSets = permissionSets;
        }

        public String getDefaultSelfTradePreventionMode() {
            return defaultSelfTradePreventionMode;
        }

        public void setDefaultSelfTradePreventionMode(String defaultSelfTradePreventionMode) {
            this.defaultSelfTradePreventionMode = defaultSelfTradePreventionMode;
        }

        public List<String> getAllowedSelfTradePreventionModes() {
            return allowedSelfTradePreventionModes;
        }

        public void setAllowedSelfTradePreventionModes(List<String> allowedSelfTradePreventionModes) {
            this.allowedSelfTradePreventionModes = allowedSelfTradePreventionModes;
        }

        //Ищет фильтр по типу
		public Filter getFilterByType(String string) {
			if (this.filters!=null) 
				for (int i=0; i< this.filters.size(); i++ )
					if (this.filters.get(i).filterType.equals(string))
						return this.filters.get(i);
			
			return null;
		}


	    public ObservableList<Kline> getKlinesList() {
	        return klinesList;
	    }

	    public void setKlinesList(ObservableList<Kline> klinesList) {
	        this.klinesList = klinesList;
	    }			
	    
	    public void addAllKlines(ObservableList<Kline> klinesList) {
	    	this.klinesList = klinesList;
	    }
	    
	    public void addKline(Kline kline) {
	    	this.klinesList.add(kline);
	    }
	    
	    public ObservableList<Kline> getKlines() {
	    	return this.klinesList;
	    }
	    
	    public void clearKlinesList() {
	    	this.klinesList.clear();;
	    }
}
