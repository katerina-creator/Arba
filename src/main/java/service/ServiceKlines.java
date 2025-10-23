package main.java.service;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.json.JSONArray;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.api.binance.BinanceRestClient;
import main.java.api.binance.RateLimitedTaskScheduler;
import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.controllers.EventHandlerController.TaskErrorHandler;
import main.java.controllers.EventHandlerController.TaskMessageHandler;
import main.java.database.DatabaseManager;
import main.java.database.service.DatabaseServiceKlines;
import main.java.database.service.DatabaseServiceSymbolInfo;
import main.java.models.IndicatorEntry;
import main.java.models.Kline;
import main.java.models.SymbolInfo;
import main.java.models.Ticker;

public class ServiceKlines implements AbstractService <Kline>{
    private final BinanceRestClient restClient;
    private final TaskMessageHandler messageHandler;
    private final TaskErrorHandler errorHandler;
    private RateLimitedTaskScheduler limiter = new RateLimitedTaskScheduler(20);
	private DatabaseServiceKlines dbServiceKlines;
	
	private final ServiceTicker serviceTicker;
	
	public DatabaseServiceKlines getDatabaseService() {
		return dbServiceKlines;
	}

    public ServiceKlines(BinanceRestClient restClient, DatabaseManager dbManager, ServiceTicker serviceTicker,
                               TaskMessageHandler messageHandler, TaskErrorHandler errorHandler,
                               RateLimitedTaskScheduler limiter) {
        this.restClient = restClient;
        this.serviceTicker = serviceTicker;
        this.messageHandler = messageHandler;
        this.errorHandler = errorHandler;

        this.limiter = limiter;
        
        this.dbServiceKlines = new DatabaseServiceKlines(dbManager);
    }

	public void setDbServiceKlines(DatabaseServiceKlines dbServiceKlines) {this.dbServiceKlines = dbServiceKlines;}

	public CompletableFuture<List<Ticker>> maintainKlinesHistory(List<Ticker> currentTickers) {
	    List<CompletableFuture<Ticker>> futures = new ArrayList<>();

	    for (Ticker ticker : currentTickers) {
	        String symbol = ticker.getSymbol();
	        CompletableFuture<Ticker> future = new CompletableFuture<>();

	        limiter.submit(() -> {
	            try {
	                // 1. Загружаем/обновляем историю
	                maintainKlinesHistorySingle(symbol);

	                // 2. Загружаем последние свечи
	                List<Kline> klines = dbServiceKlines.getLastKlines(symbol, 100);

	                // 3. Привязываем свечи к тикеру
	                ticker.setKlinesList(FXCollections.observableArrayList(klines));

	                // 4. Завершаем future
	                future.complete(ticker);

	            } catch (Exception e) {
	                messageHandler.onMessage("❌ Ошибка при обработке " + symbol + ": " + e.getMessage());
	                errorHandler.onError(e);
	                future.completeExceptionally(e);
	            }
	        });

	        futures.add(future);
	    }

	    return CompletableFuture
	            .allOf(futures.toArray(new CompletableFuture[0]))
	            .thenApply(v -> futures.stream()
	                    .map(f -> {
	                        try {
	                            return f.get(); // блокирующий вызов
	                        } catch (Exception e) {
	                            return null;
	                        }
	                    })
	                    .filter(Objects::nonNull)
	                    .collect(Collectors.toList()));
	}

    public void maintainKlinesHistorySingle(String symbol) {
		
        long now = System.currentTimeMillis();
        long cutoffTime = now - TimeUnit.DAYS.toMillis(60);

            Long lastKlineTime = null;
			try {
				lastKlineTime = dbServiceKlines.getLastKlineTime(symbol);
			} catch (SQLException e) {
			    messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppMessage.ERROR_DB_SELECT_LAST_KLINES.getMessage() + symbol);
	            errorHandler.onError(e);
			} catch (IOException e) {
				messageHandler.onMessage(AppMessage.ERROR_FILE.getMessage() + AppUrl.URL_SQL_SELECT_LAST_KLINE.getURL() + e.getMessage());
		        errorHandler.onError(e);
			}

            if (lastKlineTime != null) {
                if (lastKlineTime >= now - TimeUnit.DAYS.toMillis(1)) {
                    return; // история полная
                }

                int moved = 0;
				try {
					try {
						moved = dbServiceKlines.archiveOldKlines(symbol, cutoffTime);
					} catch (InterruptedException e) {
						 Thread.currentThread().interrupt();
						 messageHandler.onMessage("⚠️ Прерывание при архивировании " + symbol);
					} catch (IOException e) {
						messageHandler.onMessage(AppMessage.ERROR_FILE.getMessage() + AppUrl.URL_SQL_SCRIPT_KLINES_ARCHIVE.getURL());
				        errorHandler.onError(e);
					}
	                 messageHandler.onMessage(AppMessage.MSG_DB_INSERT_KLINES_ARCHIVE.getMessage() + moved + " (" + symbol + ")");

				} catch (SQLException e) {
		            messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppMessage.ERROR_DB_SCRIPT_KLINES_ARCHIVE.getMessage() + symbol);
		            errorHandler.onError(e);
				}

                long startTime = lastKlineTime + TimeUnit.DAYS.toMillis(1);
                updateRange(symbol, startTime, now);

            } else {
                Long archiveLast;
				try {
					archiveLast = dbServiceKlines.getLastKlineTimeArchive(symbol);
		               long sixtyDaysAgo = cutoffTime;

		                if (archiveLast != null) {
		                    long historyStart = archiveLast + TimeUnit.DAYS.toMillis(1);
		                    long historyEnd = sixtyDaysAgo - TimeUnit.DAYS.toMillis(1);
		                    updateRangeToArchive(symbol, historyStart, historyEnd);
		                    updateRange(symbol, sixtyDaysAgo, now);
		                } else {
		                    long historyStart = LocalDate.of(2023, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
		                    long historyEnd = sixtyDaysAgo - TimeUnit.DAYS.toMillis(1);
		                    updateRangeToArchive(symbol, historyStart, historyEnd);
		                    updateRange(symbol, sixtyDaysAgo, now);
		                }
				} catch (SQLException e) {
		            messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppMessage.ERROR_DB_SELECT_LAST_KLINES_ARCHIVE.getMessage() + symbol);
		            errorHandler.onError(e);
				} catch (IOException e) {
					messageHandler.onMessage(AppMessage.ERROR_FILE.getMessage() + AppUrl.URL_SQL_SELECT_LAST_KLINES_ARCHIVE.getURL());
			        errorHandler.onError(e);
				}
            }                      

    }

    private void updateRange(String symbol, long startTime, long endTime) {
        try {
        	/*messageHandler.onMessage("📤 REST-запрос: " + symbol +
                    " с " + startTime +
                    " по " + endTime);
                    */
        	List<JSONArray> raw = limiter.submitAndGet(() -> restClient.getKlines(symbol, "1d", 1000, startTime, endTime));
            ObservableList<Kline> newKlines = FXCollections.observableArrayList();
            for (JSONArray arr : raw) {
                Kline k = new Kline(arr);
                k.setSymbol(symbol);
                newKlines.add(k);
            }
            if (!newKlines.isEmpty()) {
                long count;
				try {
					count = dbServiceKlines.update(newKlines);
	                messageHandler.onMessage(AppMessage.MSG_DB_LOAD_KLINES.getMessage() + symbol + " - " + count);
				} catch (SQLException e) {
		            messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppMessage.ERROR_DB_INSERT_KLINES.getMessage() + symbol);
		            errorHandler.onError(e);
				}

            }
        } catch (IOException e) {
      	  messageHandler.onMessage(AppMessage.ERROR_FILE.getMessage() + AppUrl.URL_SQL_UPDATE_SYMBOLINFO_HYSTORY_FOR_UPDATE.getURL());
          errorHandler.onError(e);
        }
    }

    private void updateRangeToArchive(String symbol, long startTime, long endTime) {
        try {
      //  	messageHandler.onMessage("📤 REST-запрос: " + symbol + " с " + startTime + " по " + endTime);
            List<JSONArray> raw = limiter.submitAndGet(() -> restClient.getKlines(symbol, "1d", 1000, startTime, endTime));
            ObservableList<Kline> newKlines = FXCollections.observableArrayList();
            for (JSONArray arr : raw) {
                Kline k = new Kline(arr);
                k.setSymbol(symbol);
                newKlines.add(k);
            }
            if (!newKlines.isEmpty()) {
                long count;
				try {
					count = dbServiceKlines.updateDataToArchive(newKlines);
	                messageHandler.onMessage(AppMessage.MSG_DB_LOAD_KLINES_ARCHIVE.getMessage() + symbol + " - "  + count);
				} catch (SQLException e) {
		            messageHandler.onMessage("updateDataToArchive: " + AppMessage.ERROR_DB_SQL.getMessage() + AppMessage.ERROR_DB_INSERT_KLINES_ARCHIVE.getMessage() + symbol);
		            errorHandler.onError(e);
				}
            }
        } catch (IOException e) {
            messageHandler.onMessage("updateRangeToArchive: " + AppMessage.ERROR_FILE.getMessage()  + symbol + "- " + e.getMessage());
            errorHandler.onError(e);
        }
    }

    public List<Ticker> calculateIndicatorsFromHistory(List<SymbolInfo> symbols, List<Ticker> currentTickers) {
        List<Ticker> result = new ArrayList<>();

        for (SymbolInfo info : symbols) {
            String symbol = info.getSymbol();

            try {
                List<Kline> klines = dbServiceKlines.getLastKlines(symbol, 100);

                if (klines == null || klines.size() < 20) {  
                    messageHandler.onMessage(AppMessage.ERROR_DB_NOT_ENOUGH_KLINES.getMessage() + symbol);
                    continue;
                }

                // 🔍 Ищем тикер или создаём новый
                Ticker ticker = currentTickers.stream()
                        .filter(t -> t.getSymbol().equals(symbol))
                        .findFirst()
                        .orElse(new Ticker(symbol));

                // 🕯️ Устанавливаем свечи
                ticker.setKlinesList(FXCollections.observableArrayList(klines));

                // 📈 Расчёт всех индикаторов через встроенный метод
                ticker.calculateAllIndicators();

                // 💾 Сохраняем, если индикаторы рассчитаны
                IndicatorEntry entry = ticker.getIndicatorEntry();
                if (entry != null) {
                	serviceTicker. getDbServiceIndicators().save(entry);
                    result.add(ticker);
                    messageHandler.onMessage("✅ Индикаторы сохранены для " + symbol);
                } else { 
                    messageHandler.onMessage(AppMessage.ERROR_DB_NOT_CALCULATED_INDICATORS.getMessage() + symbol);
                }

        } catch (IOException e) {
        	 messageHandler.onMessage("calculateIndicatorsFromHistory " + AppMessage.ERROR_FILE.getMessage()  + symbol + "- " + e.getMessage());
             errorHandler.onError(e);
		}
            catch (SQLException e) {
           	 messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppMessage.ERROR_DB_CALCULATED_INDICATORS.getMessage() + symbol);
                errorHandler.onError(e);
   		}
        }

        return result;
    }

	@Override
	public List<Kline> getAll() throws SQLException, IOException {
		return dbServiceKlines.getAll();
	}

	@Override
	public long update(List<Kline> data) throws SQLException, IOException {
		return dbServiceKlines.update(data);
	}
}
