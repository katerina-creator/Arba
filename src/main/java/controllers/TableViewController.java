package main.java.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableView;
import main.java.application.AppMessage;
import main.java.controllers.EventHandlerController.TaskErrorHandler;
import main.java.controllers.EventHandlerController.TaskMessageHandler;
import main.java.service.AbstractService;

public abstract class TableViewController<T> {

    private TableView<T> tableView;
    private AbstractService<T> service;
    private final ObservableList<T> observableList = FXCollections.observableArrayList();

    
    protected TaskMessageHandler messageHandler;
	protected TaskErrorHandler errorHandler;
    
    public TableViewController() {
		// Пустой, если используется с FXML
	}

    public TableViewController(TableView<T> tableView) {
    	this.tableView = tableView;
    }

    public void setTableView(TableView<T> tableView) {
        this.tableView = tableView;
        if (tableView != null) {
            tableView.setItems(observableList); // <- Привязываем один раз
        }
    }


    public TableView<T> getTableView() {
        return this.tableView;
    }

    public AbstractService<T> getService() {
        return service;
    }

    public void setService(AbstractService<T> service) {
        this.service = service;
    }
    
	public void setMessageHandler(TaskMessageHandler handler) {
		this.messageHandler = handler;
	}

	public void setErrorHandler(TaskErrorHandler handler) {
		this.errorHandler = handler;
	}

    public abstract void initializeTable() throws SQLException, IOException;

    public void refreshTableData() {
    	 new Thread(() -> {
    	        try {
    	            List<T> dataList = service.getAll();
    	            Platform.runLater(() -> observableList.setAll(dataList));
    	        } catch (SQLException | IOException e) {
    	            messageHandler.onMessage(AppMessage.ERROR_TABLE.getMessage() + tableView.getId());
    	            errorHandler.onError(e);
    	        }
    	    }).start();
    }
    
 // ✅ Метод для асинхронной загрузки данных
    public void loadDataAsync() {
        if (service == null || tableView == null) {
            if (messageHandler != null) {
                messageHandler.onMessage(AppMessage.ERROR_TABLE.getMessage());
            }
            return;
        }

        Thread thread = new Thread(() -> {
            try {
                List<T> dataList = service.getAll();
                Platform.runLater(() -> observableList.setAll(dataList));
            } catch (Exception e) {
                messageHandler.onMessage(AppMessage.ERROR_DATA_LOAD_ASYNC.getMessage());
                errorHandler.onError(e);
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

}