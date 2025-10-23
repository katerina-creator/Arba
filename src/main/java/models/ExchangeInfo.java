package main.java.models;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import org.json.JSONArray;
import org.json.JSONObject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.models.handlers.SymbolInfoHandler;

public class ExchangeInfo {
		 
	 	private String timezone;
	    private long serverTime;
	    private List<RateLimit> rateLimits;
	    private List<Object> exchangeFilters; // Возможно, потребуется замена Object на конкретный тип, если exchangeFilters будут содержать данные
	    private ObservableList<SymbolInfo> symbolInfoSet;

	    // Вложенный класс для RateLimit
	    public static class RateLimit {
	        private String rateLimitType;
	        private String interval;
	        private int intervalNum;
	        private int limit;

	        // Геттеры и сеттеры
	        public String getRateLimitType() {
	            return rateLimitType;
	        }

	        public void setRateLimitType(String rateLimitType) {
	            this.rateLimitType = rateLimitType;
	        }

	        public String getInterval() {
	            return interval;
	        }

	        public void setInterval(String interval) {
	            this.interval = interval;
	        }

	        public int getIntervalNum() {
	            return intervalNum;
	        }

	        public void setIntervalNum(int intervalNum) {
	            this.intervalNum = intervalNum;
	        }

	        public int getLimit() {
	            return limit;
	        }

	        public void setLimit(int limit) {
	            this.limit = limit;
	        }
	    }
	    	    
	 // Конструктор jsonFrom
	    public ExchangeInfo(JSONObject jsonResponse) {
	    	JSONObject response = jsonResponse.optJSONObject("result");
			
	        this.timezone = response.optString("timezone");
	        this.serverTime = response.optLong("serverTime");

	        // Инициализация rateLimits
	        this.rateLimits = new ArrayList<>();
	        JSONArray rateLimitsArray = response.optJSONArray("rateLimits");	        
	        
	        if (rateLimitsArray != null) {
	            for (int i = 0; i < rateLimitsArray.length(); i++) {
	                JSONObject rateLimitJson = rateLimitsArray.getJSONObject(i);
	                RateLimit rateLimit = new RateLimit();
	                rateLimit.setRateLimitType(rateLimitJson.optString("rateLimitType"));
	                rateLimit.setInterval(rateLimitJson.optString("interval"));
	                rateLimit.setIntervalNum(rateLimitJson.optInt("intervalNum"));
	                rateLimit.setLimit(rateLimitJson.optInt("limit"));
	                this.rateLimits.add(rateLimit);
	            }
	        }

	        // Инициализация exchangeFilters
	        this.exchangeFilters = new ArrayList<>();
	        JSONArray exchangeFiltersArray = response.optJSONArray("exchangeFilters");
			
	        if (exchangeFiltersArray != null) {
	            for (int i = 0; i < exchangeFiltersArray.length(); i++) {
	                this.exchangeFilters.add(exchangeFiltersArray.get(i));
	            }
	        }

	        // Инициализация symbols и symbolInfoSet
	        this.symbolInfoSet =  FXCollections.observableArrayList();
	    	SymbolInfoHandler symbolInfoHandler = new SymbolInfoHandler();
	    	symbolInfoSet = symbolInfoHandler.handleResponse(response);
	        }
	    
	    @Override
	    public String toString() {
	        StringBuilder sb = new StringBuilder();
	        sb.append("ExchangeInfo {")
	          .append("\n  timezone='").append(timezone).append('\'')
	          .append(",\n  serverTime=").append(serverTime)
	          .append(",\n  rateLimits=").append(rateLimits)
	          .append(",\n  exchangeFilters=").append(exchangeFilters)
	          .append(",\n  symbolInfoSet=").append(symbolInfoSet)
	          .append("\n}");
	        return sb.toString();
	    }
	    
	    //Геттеры и сеттеры
	    public String getTimezone() {
	        return timezone;
	    }

	    public void setTimezone(String timezone) {
	        this.timezone = timezone;
	    }

	    public long getServerTime() {
	        return serverTime;
	    }

	    public void setServerTime(long serverTime) {
	        this.serverTime = serverTime;
	    }

	    public List<RateLimit> getRateLimits() {
	        return rateLimits;
	    }

	    public void setRateLimits(List<RateLimit> rateLimits) {
	        this.rateLimits = rateLimits;
	    }

	    public List<Object> getExchangeFilters() {
	        return exchangeFilters;
	    }

	    public void setExchangeFilters(List<Object> exchangeFilters) {
	        this.exchangeFilters = exchangeFilters;
	    }

	    public ObservableList<SymbolInfo> getSymbols() {
	        return symbolInfoSet;
	    }

	    public void setSymbols(	ObservableList<SymbolInfo> symbolInfoSet) {
	        this.symbolInfoSet = symbolInfoSet;
	    }

}
