package main.java.service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import javafx.collections.FXCollections;
import main.java.api.binance.BinanceRestClient;
import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.controllers.EventHandlerController.TaskErrorHandler;
import main.java.controllers.EventHandlerController.TaskMessageHandler;
import main.java.database.DatabaseManager;
import main.java.database.service.DatabaseService;
import main.java.database.service.DatabaseServiceSymbolInfo;
import main.java.models.ExchangeInfo;
import main.java.models.SymbolInfo;

public class ServiceSymbolInfo implements AbstractService <SymbolInfo> {

	private final BinanceRestClient restClient;
    private final DatabaseServiceSymbolInfo dbServiceSymbolInfo;
    
    private final TaskMessageHandler messageHandler;
    private final TaskErrorHandler errorHandler;

    private ExchangeInfo exchangeInfo;
    public static  List<SymbolInfo> listSymbolInfo;
    
	public static List<SymbolInfo> getListSymbolInfo() {return listSymbolInfo;}
	public DatabaseServiceSymbolInfo getDatabaseService() { return dbServiceSymbolInfo;}
    
	public ServiceSymbolInfo(BinanceRestClient restClient, DatabaseManager dbManager,
                                     TaskMessageHandler messageHandler, TaskErrorHandler errorHandler) {
        this.restClient = restClient;
        this.messageHandler = messageHandler;
        this.errorHandler = errorHandler;
        
		this.dbServiceSymbolInfo = new DatabaseServiceSymbolInfo(dbManager);
        try {
				listSymbolInfo = FXCollections.observableArrayList(dbServiceSymbolInfo.getAll());
	            messageHandler.onMessage(AppMessage.MSG_DB_SELECT_SYMBOLINFO_SUCCESS.getMessage());
			} catch (IOException e) {
	            messageHandler.onMessage(AppMessage.ERROR_DB_DOWNLOAD.getMessage() + AppMessage.ERROR_FILE.getMessage() + AppUrl.URL_SQL_SELECT_SYMBOLINFO_NOTRASH.getURL());
	            errorHandler.onError(e);
			}catch (SQLException e) {
	            messageHandler.onMessage(AppMessage.ERROR_DB_DOWNLOAD.getMessage() +  AppMessage.ERROR_DB_SELECT_SYMBOLINFO.getMessage());
	            errorHandler.onError(e);
			} 
    }

    public void updateSymbolInfo() {
        try {
            CompletableFuture<ExchangeInfo> future = restClient.getExchangeInfo()
                .thenApply(response -> {
                    exchangeInfo = response;
                    try {
                    	try {
							dbServiceSymbolInfo.createStructureSymbolInfo();
	                        messageHandler.onMessage(AppMessage.MSG_DB_CREATE_SYMBOLINFO.getMessage());
						} catch (SQLException e) {
					        messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppUrl.URL_SQL_CREATE_SYMBOLINFO_ALL.getURL());
				            errorHandler.onError(e);
				        }

                        long countRow;
						try {
							countRow = dbServiceSymbolInfo.update(exchangeInfo.getSymbols());
	                        messageHandler.onMessage(AppMessage.MSG_DB_COUNT_UPDATE.getMessage() + countRow);
						} catch (SQLException e) {
						     messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppUrl.URL_SQL_INSERT_SYMBOLINFO.getURL());
					         errorHandler.onError(e);
						}

                        try {
							listSymbolInfo = dbServiceSymbolInfo.getAll();
	                        messageHandler.onMessage(AppMessage.MSG_DB_UPDATE_SYMBOLINFO_SUCCESS.getMessage() );
						} catch (SQLException e) {
						     messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + AppUrl.URL_SQL_SELECT_SYMBOLINFO.getURL());
					         errorHandler.onError(e);
						}
                    } catch (IOException e) {
					     messageHandler.onMessage(AppMessage.ERROR_DB_SQL.getMessage() + e.getMessage() + e);
				         errorHandler.onError(e);
                    }
                    messageHandler.onMessage(AppMessage.MSG_SERVER_EXCHANGEINFO_SUCCESS.getMessage());
                    return response;
                })
                .exceptionally(ex -> {
                    if (ex instanceof NullPointerException) {
                        messageHandler.onMessage(AppMessage.ERROR_SERVER_REQUEST.getMessage());
                    } else if (ex instanceof IllegalStateException) {
                        messageHandler.onMessage(AppMessage.ERROR_SERVER_NOT_CONNECT.getMessage());
                    } else {
                        messageHandler.onMessage(AppMessage.ERROR_SERVER.getMessage());
                    }
                    errorHandler.onError((Exception) ex);
                    return null;
                });

            future.thenAccept(info -> {
                if (info != null) {
                    messageHandler.onMessage(AppMessage.MSG_SERVER_EXCHANGEINFO_SUCCESS.getMessage());
                }
            });

        } catch (Exception e) {
            messageHandler.onMessage(AppMessage.ERROR_SERVER.getMessage() + e.getMessage());
            errorHandler.onError(e);
        } 
    }

    public ExchangeInfo getExchangeInfo() {
        return exchangeInfo;
    }
    
	@Override
	public List<SymbolInfo> getAll() throws SQLException, IOException {
		return dbServiceSymbolInfo.getAll();
	}
	@Override
	public long update(List<SymbolInfo> data) throws SQLException, IOException {
		return dbServiceSymbolInfo.update(data);
	}
}
