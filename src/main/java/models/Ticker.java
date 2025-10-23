package main.java.models;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Ticker implements Comparable<Ticker>{
	ObservableList<Kline> klinesList = FXCollections.observableArrayList(); 
	

    private String symbol;
    private BigDecimal priceChange;
    private BigDecimal  priceChangePercent;
    private BigDecimal weightedAvgPrice;
    private BigDecimal openPrice;
    private BigDecimal highPrice;
    private BigDecimal lowPrice;
    private BigDecimal lastPrice;
    private BigDecimal volume;
    private BigDecimal quoteVolume;
    private long openTime;
    private long closeTime;
    private int firstId;
    private int lastId;
    private int tradeCount;
    
    private IndicatorEntry indicators;

    public void setIndicatorEntry(IndicatorEntry indicators) {
        this.indicators = indicators;
    }

    public IndicatorEntry getIndicatorEntry() {
        return indicators;
    }
    
	private final ReadOnlyIntegerWrapper historyDays = new ReadOnlyIntegerWrapper(0);
    private final ReadOnlyObjectWrapper<BigDecimal> sma = new ReadOnlyObjectWrapper<>(BigDecimal.ZERO);

    public ReadOnlyObjectProperty<BigDecimal> smaProperty() {
        return sma.getReadOnlyProperty();
    }

    public BigDecimal getSma() {
        return sma.get();
    }

    public void updateSMA(int period) {
        if (klinesList == null || klinesList.size() < period) {
            sma.set(BigDecimal.ZERO);
            return;
        }

        BigDecimal sum = BigDecimal.ZERO;
        for (int i = klinesList.size() - period; i < klinesList.size(); i++) {
            BigDecimal close = klinesList.get(i).getClosePrice();
            if (close != null) {
                sum = sum.add(close);
            }
        }

        sma.set(sum.divide(BigDecimal.valueOf(period), 2, RoundingMode.HALF_UP));
    }

    
    public Ticker () {
    }
   
	public Ticker(String symbol) {
		this.symbol = symbol;
	}

	public Ticker fromJson(JSONObject json) {
	    this.setSymbol(json.getString("s"));                  // Symbol
	    this.setPriceChange(json.getBigDecimal("p"));         // Price change
	    this.setPriceChangePercent(json.getBigDecimal("P"));  // Price change percent
	    this.setWeightedAvgPrice(json.getBigDecimal("w"));    // Weighted average price
	    this.setOpenPrice(json.getBigDecimal("o"));           // Open price
	    this.setHighPrice(json.getBigDecimal("h"));           // High price
	    this.setLowPrice(json.getBigDecimal("l"));            // Low price
	    this.setLastPrice(json.getBigDecimal("c"));           // Last (close) price
	    this.setVolume(json.getBigDecimal("v"));              // Base volume
	    this.setQuoteVolume(json.getBigDecimal("q"));         // Quote volume
	    this.setOpenTime(json.getLong("O"));                  // Open time
	    this.setCloseTime(json.getLong("C"));                 // Close time
	    this.setFirstId(json.getInt("F"));                    // First trade ID
	    this.setLastId(json.getInt("L"));                     // Last trade ID
	    this.setTradeCount(json.getInt("n"));                      // Number of trades
	    return this;
	}

    @Override
    public int compareTo(Ticker other) {
        return this.symbol.compareTo(other.symbol);
    }
    
    @Override
    public String toString() {
        return "Ticker{" +
                "symbol='" + symbol + '\'' +
                ", priceChange='" + priceChange + '\'' +
                ", priceChangePercent='" + priceChangePercent + '\'' +
                ", weightedAvgPrice='" + weightedAvgPrice + '\'' +
                ", openPrice='" + openPrice + '\'' +
                ", highPrice='" + highPrice + '\'' +
                ", lowPrice='" + lowPrice + '\'' +
                ", lastPrice='" + lastPrice + '\'' +
                ", volume='" + volume + '\'' +
                ", quoteVolume='" + quoteVolume + '\'' +
                ", openTime=" + openTime +
                ", closeTime=" + closeTime +
                ", firstId=" + firstId +
                ", lastId=" + lastId +
                ", tradeCount=" + tradeCount +
                '}';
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

    
    /* ИНДИКАТОРЫ*/
    
    /* Перекупленность/перепроданность определяется как процентное отклонение текущей цены (lastPrice)
     * от средней взвешенной цены (weightedAvgPrice).
     * 
     * Формула:
     *   percentageDifference = ((lastPrice - weightedAvgPrice) / weightedAvgPrice) * 100			
     * 
     * Если процент превышает заданный порог (например, 10%), это считается перекупленностью.
     */
    
    public BigDecimal calculatedDifference() {
    	if (getLastPrice() != null && getWeightedAvgPrice() != null && getWeightedAvgPrice().compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal diff = getLastPrice()
                    .subtract(getWeightedAvgPrice())
                    .divide(getWeightedAvgPrice(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            return diff;
        } else {
            return null;
        }
    }
        
    
    /* Простая скользящая средняя (SMA - Simple Moving Average)
	 * Среднее значение цены закрытия за N последних свечей. 
	 */
    
    public BigDecimal calculateSMA(int period) {
        if (klinesList == null || klinesList.size() < period) return BigDecimal.ZERO;

        BigDecimal sum = BigDecimal.ZERO;
        for (int i = klinesList.size() - period; i < klinesList.size(); i++) {
            BigDecimal close = klinesList.get(i).getClosePrice();
            if (close != null) {
                sum = sum.add(close);
            }
        }
        return sum.divide(BigDecimal.valueOf(period), 2, RoundingMode.HALF_UP);
    }

    
    /* Экспоненциальная скользящая средняя (EMA - Exponential Moving Average)
	 * EMA придает больший вес последним значениям, что делает её чувствительнее к изменениям.
	 */
    
    public BigDecimal calculateEMA(int period) {
        if (klinesList.size() < period) return BigDecimal.ZERO;

        BigDecimal multiplier = BigDecimal.valueOf(2.0 / (period + 1));
        BigDecimal ema = calculateSMA(period);

        for (int i = klinesList.size() - period + 1; i < klinesList.size(); i++) {
        	BigDecimal lastClosePrice = (klinesList.isEmpty()) ? BigDecimal.ZERO : klinesList.get(klinesList.size() - 1).getClosePrice();
            ema = lastClosePrice
                .subtract(ema)
                .multiply(multiplier)
                .add(ema);
        }
        return ema;
    }
    
    
    /* Индекс относительной силы (RSI - Relative Strength Index)
	 *	RSI измеряет скорость и изменение ценовых движений, помогает выявить перекупленность и перепроданность  
	 */
    
    public BigDecimal calculateRSI(int period) {
        if (klinesList.size() < period) return BigDecimal.ZERO;

        BigDecimal avgGain = BigDecimal.ZERO;
        BigDecimal avgLoss = BigDecimal.ZERO;

        for (int i = klinesList.size() - period + 1; i < klinesList.size(); i++) {
            BigDecimal change = klinesList.get(i).getClosePrice().subtract(klinesList.get(i - 1).getClosePrice());

            if (change.compareTo(BigDecimal.ZERO) > 0) {
                avgGain = avgGain.add(change);
            } else {
                avgLoss = avgLoss.add(change.abs());
            }
        }

        avgGain = avgGain.divide(BigDecimal.valueOf(period), RoundingMode.HALF_UP);
        avgLoss = avgLoss.divide(BigDecimal.valueOf(period), RoundingMode.HALF_UP);

        if (avgLoss.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.valueOf(100);

        BigDecimal rs = avgGain.divide(avgLoss, RoundingMode.HALF_UP);
        return BigDecimal.valueOf(100).subtract(
                BigDecimal.valueOf(100).divide(rs.add(BigDecimal.ONE), RoundingMode.HALF_UP));
    }
    
    /* Индикатор MACD (Moving Average Convergence Divergence)
	 *	MACD показывает разницу между быстрой и медленной скользящей средней.  
	 */
    
    public BigDecimal calculateMACD() {
        BigDecimal ema12 = calculateEMA(12);
        BigDecimal ema26 = calculateEMA(26);
        return ema12.subtract(ema26);
    }

    public BigDecimal calculateMACDSignal() {
        List<BigDecimal> macdValues = new ArrayList<>();
        for (int i = 0; i < klinesList.size(); i++) {
            macdValues.add(calculateMACD());
        }
        return calculateEMA(9); // Signal line - EMA(9) от MACD
    }
    
    /*  Полосы Боллинджера (Bollinger Bands) - показывают волатильность рынка.
	 *	Средняя линия: SMA(N)
	 *	Верхняя полоса: SMA(N) + (StdDev * 2)
	 *	Нижняя полоса: SMA(N) - (StdDev * 2)	
	 */
    
    public BigDecimal calculateStandardDeviation(int period) {
        if (klinesList.size() < period) return BigDecimal.ZERO;

        BigDecimal mean = calculateSMA(period);
        BigDecimal varianceSum = BigDecimal.ZERO;

        for (int i = klinesList.size() - period; i < klinesList.size(); i++) {
            BigDecimal diff = klinesList.get(i).getClosePrice().subtract(mean);
            varianceSum = varianceSum.add(diff.multiply(diff));
        }

        BigDecimal variance = varianceSum.divide(BigDecimal.valueOf(period), RoundingMode.HALF_UP);
        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue()));
    }

    public BigDecimal[] calculateBollingerBands(int period) {
        BigDecimal sma = calculateSMA(period);
        BigDecimal stdDev = calculateStandardDeviation(period);

        BigDecimal upperBand = sma.add(stdDev.multiply(BigDecimal.valueOf(2)));
        BigDecimal lowerBand = sma.subtract(stdDev.multiply(BigDecimal.valueOf(2)));

        return new BigDecimal[]{upperBand, sma, lowerBand};
    }
    
    /*  ATR (Средний истинный диапазон - Average True Range)
	 *	ATR измеряет волатильность рынка	
	 */
    
    public BigDecimal calculateATR(int period) {
        if (klinesList.size() < period) return BigDecimal.ZERO;

        BigDecimal atrSum = BigDecimal.ZERO;

        for (int i = klinesList.size() - period + 1; i < klinesList.size(); i++) {
            BigDecimal high = klinesList.get(i).getHighPrice();
            BigDecimal low = klinesList.get(i).getLowPrice();
            BigDecimal prevClose = klinesList.get(i - 1).getClosePrice();

            BigDecimal tr = high.subtract(low)
                    .max(high.subtract(prevClose).abs())
                    .max(low.subtract(prevClose).abs());

            atrSum = atrSum.add(tr);
        }

        return atrSum.divide(BigDecimal.valueOf(period), RoundingMode.HALF_UP);
    }
    
    public void calculateAllIndicators() {
    	if (klinesList == null || klinesList.isEmpty()) {
            return;
        }

        String symbol = this.getSymbol();
        String timeframe = "1h"; // или "1d" — подставь свою текущую временную метку
        long closeTime = klinesList.get(klinesList.size() - 1).getCloseTime(); // последний close_time

        BigDecimal sma20 = calculateSMA(20);
        BigDecimal sma50 = calculateSMA(50);
        BigDecimal rsi14 = calculateRSI(14);
        BigDecimal macd = calculateMACD();
        BigDecimal macdSignal = calculateMACDSignal();
        BigDecimal[] boll = calculateBollingerBands(20);
        BigDecimal atr14 = calculateATR(14);
        BigDecimal diffPercent = calculatedDifference();

        IndicatorEntry entry = new IndicatorEntry(
            symbol,
            timeframe,
            closeTime,
            sma20,
            sma50,
            rsi14,
            macd,
            macdSignal,
            boll[0], // upper
            boll[1], // middle
            boll[2], // lower
            atr14,
            diffPercent
        );

        this.setIndicatorEntry(entry);
    }
    
    /* GETTER AND SETTERS */
    
    public ObservableList<Kline> getKlinesList() {
        return klinesList;
    }

    public void setKlinesList(ObservableList<Kline> klinesList) {
        this.klinesList = klinesList;
    }
        
    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public BigDecimal getPriceChange() {
        return priceChange;
    }

    public void setPriceChange(BigDecimal bigDecimal) {
        this.priceChange = bigDecimal;
    }

    public BigDecimal  getPriceChangePercent() {
        return priceChangePercent;
    }

    public void setPriceChangePercent(BigDecimal  priceChangePercent) {
        this.priceChangePercent = priceChangePercent;
    }

    public BigDecimal getWeightedAvgPrice() {
        return weightedAvgPrice;
    }

    public void setWeightedAvgPrice(BigDecimal weightedAvgPrice) {
        this.weightedAvgPrice = weightedAvgPrice;
    }

    public BigDecimal getOpenPrice() {
        return openPrice;
    }

    public void setOpenPrice(BigDecimal openPrice) {
        this.openPrice = openPrice;
    }

    public BigDecimal getHighPrice() {
        return highPrice;
    }

    public void setHighPrice(BigDecimal highPrice) {
        this.highPrice = highPrice;
    }

    public BigDecimal getLowPrice() {
        return lowPrice;
    }

    public void setLowPrice(BigDecimal lowPrice) {
        this.lowPrice = lowPrice;
    }

    public BigDecimal getLastPrice() {
        return lastPrice;
    }

    public void setLastPrice(BigDecimal lastPrice) {
        this.lastPrice = lastPrice;
    }

    public BigDecimal getVolume() {
        return volume;
    }

    public void setVolume(BigDecimal bigDecimal) {
        this.volume = bigDecimal;
    }

    public BigDecimal getQuoteVolume() {
        return quoteVolume;
    }

    public void setQuoteVolume(BigDecimal quoteVolume) {
        this.quoteVolume = quoteVolume;
    }

    public long getOpenTime() {
        return openTime;
    }

    public void setOpenTime(long openTime) {
        this.openTime = openTime;
    }

    public long getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(long closeTime) {
        this.closeTime = closeTime;
    }

    public int getFirstId() {
        return firstId;
    }

    public void setFirstId(int firstId) {
        this.firstId = firstId;
    }

    public int getLastId() {
        return lastId;
    }

    public void setLastId(int lastId) {
        this.lastId = lastId;
    }

	public ReadOnlyIntegerWrapper getHistoryDays() {
		return historyDays;
	}

	public ReadOnlyIntegerProperty  historyDaysProperty() {
		 return historyDays.getReadOnlyProperty();
	}

	public void setHistoryDays(int days) {
		   this.historyDays.set(days);
		
	}

	public int getTradeCount() {
		return tradeCount;
	}

	public void setTradeCount(int tradeCount) {
		this.tradeCount = tradeCount;
	}
}
