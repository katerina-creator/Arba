package main.java.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class MarketSummary {

    private final IntegerProperty totalSymbols = new SimpleIntegerProperty();
    private final IntegerProperty liquidSymbols = new SimpleIntegerProperty();
    private final IntegerProperty updatedSymbols = new SimpleIntegerProperty();
    private final IntegerProperty fullHistorySymbols = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDateTime> lastUpdated = new SimpleObjectProperty<>();
    private final ObjectProperty<BigDecimal> avgVolume24h = new SimpleObjectProperty<>();
    private final StringProperty topSymbol = new SimpleStringProperty();
    private final ObjectProperty<BigDecimal> topSymbolVolume = new SimpleObjectProperty<>();
    private final IntegerProperty symbolsWithoutKlines = new SimpleIntegerProperty();

    // Геттеры и сеттеры

    public int getTotalSymbols() { return totalSymbols.get(); }
    public void setTotalSymbols(int value) { totalSymbols.set(value); }
    public IntegerProperty totalSymbolsProperty() { return totalSymbols; }
    
    public int getLiquidSymbols() { return liquidSymbols.get(); }
    public void setLiquidSymbols(int value) { liquidSymbols.set(value); }
    public IntegerProperty liquidSymbolsProperty() { return liquidSymbols; }


    public int getUpdatedSymbols() { return updatedSymbols.get(); }
    public void setUpdatedSymbols(int value) { updatedSymbols.set(value); }
    public IntegerProperty updatedSymbolsProperty() { return updatedSymbols; }

    public int getFullHistorySymbols() { return fullHistorySymbols.get(); }
    public void setFullHistorySymbols(int value) { fullHistorySymbols.set(value); }
    public IntegerProperty fullHistorySymbolsProperty() { return fullHistorySymbols; }

    public LocalDateTime getLastUpdated() { return lastUpdated.get(); }
    public void setLastUpdated(LocalDateTime value) { lastUpdated.set(value); }
    public ObjectProperty<LocalDateTime> lastUpdatedProperty() { return lastUpdated; }

    public BigDecimal getAvgVolume24h() { return avgVolume24h.get(); }
    public void setAvgVolume24h(BigDecimal value) { avgVolume24h.set(value); }
    public ObjectProperty<BigDecimal> avgVolume24hProperty() { return avgVolume24h; }

    public String getTopSymbol() { return topSymbol.get(); }
    public void setTopSymbol(String value) { topSymbol.set(value); }
    public StringProperty topSymbolProperty() { return topSymbol; }

    public BigDecimal getTopSymbolVolume() { return topSymbolVolume.get(); }
    public void setTopSymbolVolume(BigDecimal value) { topSymbolVolume.set(value); }
    public ObjectProperty<BigDecimal> topSymbolVolumeProperty() { return topSymbolVolume; }

    public int getSymbolsWithoutKlines() { return symbolsWithoutKlines.get(); }
    public void setSymbolsWithoutKlines(int value) { symbolsWithoutKlines.set(value); }
    public IntegerProperty symbolsWithoutKlinesProperty() { return symbolsWithoutKlines; }

}

