package main.java.models;

import java.math.BigDecimal;

public class IndicatorEntry {
	private final String symbol;
    public String getSymbol() {
		return symbol;
	}

	public String getTimeframe() {
		return timeframe;
	}

	public long getCloseTime() {
		return closeTime;
	}

	private final String timeframe;
    private final long closeTime;

    private final BigDecimal sma20;
    private final BigDecimal sma50;
    private final BigDecimal rsi14;
    private final BigDecimal macd;
    private final BigDecimal macdSignal;

    private final BigDecimal bbUpper;
    private final BigDecimal bbMiddle;
    private final BigDecimal bbLower;

    private final BigDecimal atr14;
    private final BigDecimal diffPercent;

    public IndicatorEntry(String symbol, String timeframe, long closeTime,
                          BigDecimal sma20, BigDecimal sma50, BigDecimal rsi14,
                          BigDecimal macd, BigDecimal macdSignal,
                          BigDecimal bbUpper, BigDecimal bbMiddle, BigDecimal bbLower,
                          BigDecimal atr14, BigDecimal diffPercent) {
        this.symbol = symbol;
        this.timeframe = timeframe;
        this.closeTime = closeTime;
        this.sma20 = sma20;
        this.sma50 = sma50;
        this.rsi14 = rsi14;
        this.macd = macd;
        this.macdSignal = macdSignal;
        this.bbUpper = bbUpper;
        this.bbMiddle = bbMiddle;
        this.bbLower = bbLower;
        this.atr14 = atr14;
        this.diffPercent = diffPercent;
    }

    // Геттеры для всех полей (можно сгенерировать)
    public BigDecimal getRsi14Safe() {
        return rsi14 != null ? rsi14 : BigDecimal.ZERO;
    }

    public BigDecimal getSma20Safe() {
        return sma20 != null ? sma20 : BigDecimal.ZERO;
    }

    public BigDecimal getSma50Safe() {
        return sma50 != null ? sma50 : BigDecimal.ZERO;
    }

    public BigDecimal getMacdSafe() {
        return macd != null ? macd : BigDecimal.ZERO;
    }

    public BigDecimal getMacdSignalSafe() {
        return macdSignal != null ? macdSignal : BigDecimal.ZERO;
    }

    public BigDecimal getBbUpperSafe() {
        return bbUpper != null ? bbUpper : BigDecimal.ZERO;
    }

    public BigDecimal getBbMiddleSafe() {
        return bbMiddle != null ? bbMiddle : BigDecimal.ZERO;
    }

    public BigDecimal getBbLowerSafe() {
        return bbLower != null ? bbLower : BigDecimal.ZERO;
    }

    public BigDecimal getAtr14Safe() {
        return atr14 != null ? atr14 : BigDecimal.ZERO;
    }
    
    public BigDecimal getDiffPercentSafe() {
        return diffPercent != null ? diffPercent : BigDecimal.ZERO;
    }

}
