package main.java.controllers;

import javafx.concurrent.Task;
import main.java.api.binance.BinanceRestClient;
import main.java.api.binance.BinanceWebSocket;
import main.java.api.binance.BinanceWebSocketListener;
import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.application.PrivateConfig;
import main.java.controllers.EventHandlerController.TaskErrorHandler;
import main.java.controllers.EventHandlerController.TaskMessageHandler;
import main.java.database.DatabaseManager;
import main.java.service.ServiceSymbolInfo;


public class EventStartController {

    private final TaskErrorHandler errorHandler;
    private final TaskMessageHandler messageHandler;
    
    private DatabaseManager dbManager;
    private BinanceWebSocket wsApiClient;
    private BinanceRestClient restClient;
    private BinanceWebSocketListener listener;

	private ServiceSymbolInfo serviceSymbolInfo;                  
    
    public DatabaseManager getDbManager() {return dbManager;}
    public BinanceWebSocket getWsApiClient() {return wsApiClient;}
	public BinanceRestClient getRestClient() {return restClient;}
	public ServiceSymbolInfo getSymbolInfoService() {return serviceSymbolInfo;}
	
	public EventStartController(String selectedServer,
            					TaskMessageHandler messageHandler,
                                TaskErrorHandler errorHandler) {
        if (selectedServer == null || errorHandler == null || messageHandler == null) {
            throw new IllegalArgumentException("EventStartController - Parameters cannot be null");
        }
        this.errorHandler = errorHandler;
        this.messageHandler = messageHandler;

        this.restClient = new BinanceRestClient(this.messageHandler, this.errorHandler);
        this.listener = new BinanceWebSocketListener(messageHandler, errorHandler);
        this.wsApiClient = new BinanceWebSocket(listener, messageHandler, errorHandler, AppUrl.URL_API_BINANCE_STREAM.getURL());

        connectToDatabaseAndLoadSymbols();   // загружаем данные из БД
    }

    /** Подключаемся к БД и загружаем symbolInfo */
    private void connectToDatabaseAndLoadSymbols() {
        try {
            dbManager = new DatabaseManager(
            		AppUrl.URL_DATABASE.getURL(),
                    PrivateConfig.DB_USER,
                    PrivateConfig.DB_PASS
            );
            messageHandler.onMessage(AppMessage.MSG_DB_CONNECT_SUCCESS.getMessage());

			this.serviceSymbolInfo = new ServiceSymbolInfo
            		(restClient, this.dbManager, messageHandler, errorHandler);   
           

        } catch (Exception e) {
            messageHandler.onMessage(AppMessage.ERROR_DB_CONNECT.getMessage() + e.getMessage());
            errorHandler.onError(e);
        }
    }

    /** Обработка исключений WebSocket */
    private void handleRuntimeException(RuntimeException e) {
        if (e instanceof SecurityException) {
            messageHandler.onMessage(AppMessage.ERROR_SERVER_SEQURITY.getMessage());
        } else if (e instanceof NullPointerException) {
            messageHandler.onMessage(AppMessage.ERROR_SERVER_REQUEST.getMessage());
        } else {
            messageHandler.onMessage(AppMessage.ERROR_SERVER.getMessage());
        }
        errorHandler.onError(e);
    }

    /** Отключение от БД */
    public void disconnectToDatabase() {
        try {
            dbManager.close();
            messageHandler.onMessage(AppMessage.MSG_DB_DISCONNECT_SUCCESS.getMessage());
        } catch (Exception e) {
            messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + e.getMessage());
            errorHandler.onError(e);
        }
    }

    /** Обработка ошибок асинхронной задачи */
    private void handleTaskExceptions(Task<?> task, TaskErrorHandler errorHandler) {
        task.setOnFailed(event -> {
            Throwable exception = task.getException();
            if (exception instanceof Exception) {
                errorHandler.onError((Exception) exception);
            }
        });
    }

    /** Обработка сообщений асинхронной задачи */
    private void handleTaskMessages(Task<?> task, TaskMessageHandler messageHandler) {
        task.messageProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                messageHandler.onMessage(newVal);
            }
        });
    }
	public BinanceWebSocketListener getListener() {
		return listener;
	}
    
}
