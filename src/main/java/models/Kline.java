package main.java.models;

import java.math.BigDecimal;

import org.json.JSONArray;

public class Kline {

	public String symbol;
	
	private long openTime;                  // Время открытия свечи
    private BigDecimal openPrice;           // Цена открытия
    private BigDecimal highPrice;           // Максимальная цена
    private BigDecimal lowPrice;            // Минимальная цена
    private BigDecimal closePrice;          // Цена закрытия
    private BigDecimal volume;              // Объем торгов
    private long closeTime;                 // Время закрытия свечи
    private BigDecimal quoteVolume;         // Объем торгов в котируемой валюте
    private int tradeCount;                 // Количество сделок
    private BigDecimal takerBuyBaseVolume;  // Объем покупок маркет ордерами (базовый актив)
    private BigDecimal takerBuyQuoteVolume; // Объем покупок маркет ордерами (котируемый актив)

    // Конструктор
    public Kline(JSONArray json) {
        this.openTime = json.getLong(0);
        this.openPrice = json.getBigDecimal(1);
        this.highPrice = json.getBigDecimal(2);
        this.lowPrice = json.getBigDecimal(3);
        this.closePrice = json.getBigDecimal(4);
        this.volume = json.getBigDecimal(5);
        this.closeTime = json.getLong(6);
        this.quoteVolume = json.getBigDecimal(7);
        this.tradeCount = json.getInt(8);
        this.takerBuyBaseVolume = json.getBigDecimal(9);
        this.takerBuyQuoteVolume = json.getBigDecimal(10);
    }

    public Kline() {
		// TODO Auto-generated constructor stub
	}

	// Геттеры
	public String getSymbol() {	return this.symbol;			}
    public long getOpenTime() { return openTime; }
    public BigDecimal getOpenPrice() { return openPrice; }
    public BigDecimal getHighPrice() { return highPrice; }
    public BigDecimal getLowPrice() { return lowPrice; }
    public BigDecimal getClosePrice() { return closePrice; }
    public BigDecimal getVolume() { return volume; }
    public long getCloseTime() { return closeTime; }
    public BigDecimal getQuoteVolume() { return quoteVolume; }
    public int getTradeCount() { return tradeCount; }
    public BigDecimal getTakerBuyBaseVolume() { return takerBuyBaseVolume; }
    public BigDecimal getTakerBuyQuoteVolume() { return takerBuyQuoteVolume; }
    
    //Сеттеры
    public void setSymbol(String symbol) { this.symbol = symbol;}
    public void setOpenTime(long openTime) { this.openTime = openTime; }
    public void setOpenPrice(BigDecimal openPrice) { this.openPrice = openPrice; }
    public void setHighPrice(BigDecimal highPrice) { this.highPrice = highPrice; }
    public void setLowPrice(BigDecimal lowPrice) { this.lowPrice = lowPrice; }
    public void setClosePrice(BigDecimal closePrice) { this.closePrice = closePrice; }
    public void setVolume(BigDecimal volume) { this.volume = volume; }
    public void setCloseTime(long closeTime) { this.closeTime = closeTime; }
    public void setQuoteVolume(BigDecimal quoteVolume) { this.quoteVolume = quoteVolume; }
    public void setTradeCount(int tradeCount) { this.tradeCount = tradeCount; }
    public void setTakerBuyBaseVolume(BigDecimal takerBuyBaseVolume) { this.takerBuyBaseVolume = takerBuyBaseVolume; }
    public void setTakerBuyQuoteVolume(BigDecimal takerBuyQuoteVolume) { this.takerBuyQuoteVolume = takerBuyQuoteVolume; }

    // Метод toString() для вывода информации
    @Override
    public String toString() {
        return "Kline{" +
                "openTime=" + openTime +
                ", openPrice=" + openPrice +
                ", highPrice=" + highPrice +
                ", lowPrice=" + lowPrice +
                ", closePrice=" + closePrice +
                ", volume=" + volume +
                ", closeTime=" + closeTime +
                ", quoteVolume=" + quoteVolume +
                ", tradeCount=" + tradeCount +
                ", takerBuyBaseVolume=" + takerBuyBaseVolume +
                ", takerBuyQuoteVolume=" + takerBuyQuoteVolume +
                '}';
    }	

}
