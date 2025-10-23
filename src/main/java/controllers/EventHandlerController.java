package main.java.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import main.java.api.binance.RateLimitedTaskScheduler;
import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.models.SymbolInfo;
import main.java.models.Ticker;
import main.java.service.ServiceKlines;
import main.java.service.ServiceMarketSummary;
import main.java.service.ServiceTicker;

import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public class EventHandlerController {

    private final MainViewController mainViewController;
    protected final EventStartController eventStartController;

    private final TaskErrorHandler errorHandler;
    private final TaskMessageHandler messageHandler;

    private final RateLimitedTaskScheduler globalRateLimiter = new RateLimitedTaskScheduler(20); // ~1200 req/min
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);
    private ScheduledExecutorService summaryScheduler = Executors.newSingleThreadScheduledExecutor();

    private final ServiceKlines serviceKlines;
    private final ServiceTicker serviceTicker;
    private final ServiceMarketSummary serviceMarketSummary;

    public interface TaskErrorHandler {
        void onError(Exception e);
    }

    public interface TaskMessageHandler {
        void onMessage(String message);
    }
    
    public EventStartController getEventStartController() {
  		return eventStartController;
  	}
    
    //Конструктор
    public EventHandlerController(MainViewController mainViewController, TaskMessageHandler messageHandler, TaskErrorHandler errorHandler) {
        if (mainViewController == null || errorHandler == null || messageHandler == null) {
            throw new IllegalArgumentException("EventHandlerController - Parameters cannot be null");
        }

        this.mainViewController = mainViewController;
        this.errorHandler = errorHandler;
        this.messageHandler = messageHandler;    
        
        this.eventStartController = new EventStartController
        		(mainViewController.selectedServer, messageHandler, errorHandler);    
        
        this.serviceMarketSummary = new ServiceMarketSummary(eventStartController.getDbManager());  
        
        this.serviceTicker = new ServiceTicker
        		(eventStartController.getDbManager(), messageHandler, errorHandler); 
        
        this.serviceKlines = new ServiceKlines
        		(eventStartController.getRestClient(), eventStartController.getDbManager(), serviceTicker,
        				messageHandler, errorHandler, globalRateLimiter); 
    }

	public ServiceKlines getServiceKlines() {
		return serviceKlines;
	}

	public ServiceTicker getServiceTicker() {
		return serviceTicker;
	}

	public ServiceMarketSummary getServiceMarketSummary() {
		return serviceMarketSummary;
	}

	public void handleEventAction(String eventId) {
        switch (eventId) {
            case "startup" -> startupMethod();
            case "clickUpdateExchangeInfo" -> eventStartController.getSymbolInfoService().updateSymbolInfo();
            default -> messageHandler.onMessage(AppMessage.ERROR.getMessage() + eventId);
        }
    }
	
	public void startupMethod() {
	    // Задача, выполняемая каждый раз по расписанию
	    Runnable task = () -> {
	        try {
	           //messageHandler.onMessage("🚦 Вошли в startupMethod()");
	        	
	            // 3. Обновление таблиц в UI
	            Platform.runLater(() -> {
	                messageHandler.onMessage("📊 Загружаем таблицы в UI");
	                mainViewController.tableMarketSummaryController.loadDataAsync();
	                mainViewController.tableMarketSummaryController.refreshTable();
	                
	                //mainViewController.tableTickersController.sortByDifferenceColumn();
	                
	                mainViewController.tableTickersController.loadDataAsync();
                    mainViewController.tableTickersController.refreshTable();
	            }); 

	            // 1. Получение данных из БД для проверки подключения
	            try {
	                serviceMarketSummary.getDatabaseService().getAll();
	            } catch (SQLException e) {
	                messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppUrl.URL_SQL_SELECT_MARKET_SUMMARY.getURL());
	                errorHandler.onError(e);
	            }

	            // 2. Обновляем агрегаты в БД
	            try {
	                serviceMarketSummary.update(List.of());
	              //  messageHandler.onMessage("✅ Обновление market_summary прошло успешно");
	            } catch (Exception e) {
	                messageHandler.onMessage(AppMessage.ERROR_DB_UPDATE_MARKET_SUMMARY.getMessage());
	                errorHandler.onError(e);
	            }
	            

	        } catch (Throwable e) {
	            messageHandler.onMessage("💥 Исключение в startupMethod: " + e.getClass().getSimpleName() + " → " + e.getMessage());
	            e.printStackTrace();
	        }
	    };

	    // ⏱ Запускаем задачу сразу и далее раз в минуту
	    summaryScheduler.scheduleAtFixedRate(task, 0, 1, TimeUnit.MINUTES);

	    // 4. Отдельно запускаем асинхронные процессы 
	    // messageHandler.onMessage("⏱ Готовимся к startTickerUpdates()");
	    this.startHistoryUpdates();
	    this.startTickerUpdates();

	}
    
	public void startHistoryUpdates() {
	    scheduler.scheduleAtFixedRate(() -> {
	        List<Ticker> currentTickers = serviceTicker.getTickersForUpdate();
	        messageHandler.onMessage(AppMessage.MSG_DB_COUNT_SYMBOLS_FOR_UPDATED_HISTORY.getMessage() + currentTickers.size());
	        
			serviceKlines.maintainKlinesHistory(currentTickers)	            
			    .thenAccept(result -> messageHandler.onMessage(AppMessage.MSG_DB_COUNT_SYMBOLS_UPDATED_HISTORY.getMessage() + currentTickers.size()));
	    }, 0, 60, TimeUnit.MINUTES);
	}

	public void startTickerUpdates() {
	    scheduler.scheduleAtFixedRate(() -> {
	        try {
	        	  messageHandler.onMessage("🟡 Начинаем обновление тикеров...");
	            // Получаем текущий список тикеров из WebSocket listener
	            List<Ticker> liveTickers = eventStartController
	                    .getWsApiClient()
	                    .getListener()
	                    .getTickerList();

	            if (liveTickers == null || liveTickers.isEmpty()) {
	                messageHandler.onMessage("⚠️ Нет тикеров для обновления");
	                return;
	            }

	            // Делаем копию, чтобы избежать проблем с потоками
	            List<Ticker> tickerSnapshot = List.copyOf(liveTickers);
	            serviceTicker.setTickerList(FXCollections.observableArrayList(tickerSnapshot));
	            
	             messageHandler.onMessage("✅ Перед запуском runAsync");
	            // Обновляем БД асинхронно и после этого — таблицу
	            CompletableFuture
	            .runAsync(() -> {
	                messageHandler.onMessage("🚀 Запущен update tikers");
					long count = serviceTicker.update(tickerSnapshot);
					messageHandler.onMessage("✅ Тикеры записаны в БД: " + count);
	            })
	                .thenRun(() -> Platform.runLater(() -> {
	                    mainViewController.tableTickersController.loadDataAsync(); // Загружаем заново из БД
	                    // refreshTable можно оставить, если требуется, но часто он уже не нужен
	                }));

	        } catch (Exception e) {
	            errorHandler.onError(e);
	        }
	    }, 10, 120, TimeUnit.SECONDS);
	}

	public void shutdown() {
	    if (summaryScheduler != null && !summaryScheduler.isShutdown()) {
	        summaryScheduler.shutdownNow();
	    }
	    if (scheduler != null && !scheduler.isShutdown()) {
	        scheduler.shutdownNow();
	    }

	    try {
	        scheduler.awaitTermination(5, TimeUnit.SECONDS);
	        summaryScheduler.awaitTermination(5, TimeUnit.SECONDS);
	    } catch (InterruptedException e) {
	        messageHandler.onMessage("⚠️ Прерывание при завершении планировщиков");
	    }

	    messageHandler.onMessage("✅ Планировщики остановлены, закрываем соединение с БД...");
	    eventStartController.disconnectToDatabase();
	    messageHandler.onMessage("✅ Соединение с БД закрыто");
	}

    public static String convertLongToTimeString(long timeInMillis) {
        return new SimpleDateFormat("HH:mm:ss").format(new Date(timeInMillis));
    }

    private void handleTaskExceptions(Task<?> task, TaskErrorHandler errorHandler) {
        task.setOnFailed(event -> {
            Throwable exception = task.getException();
            if (exception instanceof Exception) {
                errorHandler.onError((Exception) exception);
            }
        });
    }

    private void handleTaskMessages(Task<?> task, TaskMessageHandler messageHandler) {
        task.messageProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                messageHandler.onMessage(newValue);
            }
        });
    }
}
