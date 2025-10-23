package main.java.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.controllers.EventHandlerController.TaskErrorHandler;
import main.java.controllers.EventHandlerController.TaskMessageHandler;
import main.java.database.DatabaseManager;
import main.java.database.service.DatabaseServiceIndicators;
import main.java.database.service.DatabaseServiceTicker;
import main.java.models.IndicatorEntry;
import main.java.models.Ticker;

public class ServiceTicker implements AbstractService<Ticker> {

    private final TaskMessageHandler messageHandler;
    private final TaskErrorHandler errorHandler;
    private final DatabaseServiceTicker dbServiceTicker;
    private final DatabaseServiceIndicators dbServiceIndicators;
    private ObservableList<Ticker> tickerList = FXCollections.observableArrayList();

    public DatabaseServiceTicker getDatabaseService() {
        return dbServiceTicker;
    }

    public DatabaseServiceIndicators getDbServiceIndicators() {
		return dbServiceIndicators;
	}

	public ServiceTicker(DatabaseManager dbManager,
                         TaskMessageHandler messageHandler,
                         TaskErrorHandler errorHandler) {
        this.messageHandler = messageHandler;
        this.errorHandler = errorHandler;
        this.dbServiceTicker = new DatabaseServiceTicker(dbManager);
        this.dbServiceIndicators = new DatabaseServiceIndicators(dbManager);
    }
    
    public void setTickerList(ObservableList<Ticker> tickerList) {
        this.tickerList =  tickerList;
    }
 
    public ObservableList<Ticker> getTickerList() {
        return tickerList;
    }

    @Override
    public List<Ticker> getAll() throws SQLException, IOException {
        return dbServiceTicker.getAll();
    }

    @Override
    public long update(List<Ticker> data) {
        messageHandler.onMessage("🔄 Пытаемся обновить тикеры: " + data.size());

        // 1. Сохраняем тикеры
        long saved = 0;
		try {
			saved = dbServiceTicker.update(data);
		} catch (SQLException e) {
		    messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppMessage.ERROR_DB_INSERT_TICKERS.getMessage() + e.getMessage());
            errorHandler.onError(e);
		} catch (IOException e) {
			messageHandler.onMessage(AppMessage.ERROR_FILE.getMessage() + AppUrl.URL_SQL_INSERT_TICKER.getURL() + e.getMessage());
	        errorHandler.onError(e);
		}
		
        messageHandler.onMessage("📥 Тикеров записано в таблицу tickers: " + saved);

        // 2. Сохраняем индикаторы
        long updated = 0;
        for (Ticker ticker : data) {
            try {
                IndicatorEntry entry = new IndicatorEntry(
                    ticker.getSymbol(), "1d", ticker.getCloseTime(),
                    ticker.calculateSMA(20),
                    ticker.calculateSMA(50),
                    ticker.calculateRSI(14),
                    ticker.calculateMACD(),
                    ticker.calculateMACDSignal(),
                    ticker.calculateBollingerBands(20)[0],
                    ticker.calculateBollingerBands(20)[1],
                    ticker.calculateBollingerBands(20)[2],
                    ticker.calculateATR(14),
                    ticker.calculatedDifference()
                );

                dbServiceIndicators.save(entry);
                updated++;
            } catch (SQLException e) {
    		    messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppMessage.ERROR_DB_INSERT_INDICATORS.getMessage()+ e.getMessage());
                errorHandler.onError(e);
    		} catch (IOException e) {
    			messageHandler.onMessage(AppMessage.ERROR_FILE.getMessage() + AppUrl.URL_SQL_INSERT_INDICATOR.getURL() + e.getMessage());
    	        errorHandler.onError(e);
    		}
        }

        messageHandler.onMessage("📊 Индикаторы сохранены для: " + updated + " тикеров");

        return updated;
    }

    
	public List<Ticker> getTickersForUpdate() {
		 try {
			return dbServiceTicker.getTikersForUpdate();
		} catch (SQLException e) {
			messageHandler.onMessage("getTickersForUpdate " + AppMessage.ERROR_DB_SQL.getMessage()+ e.getMessage());
			errorHandler.onError(e);
		} catch (IOException e) {
			messageHandler.onMessage("🔄 Пытаемся обновить тикеры: " + AppMessage.ERROR_FILE.getMessage()+ e.getMessage());
			errorHandler.onError(e);
		}
		return null;
	}

    
    public void sortByOverbought(List<Ticker> tickers) {
        if (tickers == null || tickers.isEmpty()) return;

        tickers.sort(Comparator.comparing(
            (Function<Ticker, BigDecimal>) ticker -> {
                IndicatorEntry ind = ticker.getIndicatorEntry();
                return (ind != null && ind.getRsi14Safe() != null)
                    ? ind.getRsi14Safe()
                    : BigDecimal.valueOf(Double.MIN_VALUE);
            }
        ).reversed()); // сортировка по убыванию
    }
}
