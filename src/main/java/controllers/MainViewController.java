package main.java.controllers;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ResourceBundle;

import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.application.PrivateConfig;
import main.java.models.MarketSummaryRow;
import main.java.models.Ticker;

/*Экземпляр класса - главный управленец UI
 * Инициализирует интерфейс на основе FXML
 * Управляет обработкой нажатия основных управляющих элементов
 * Отправляет сообщения в TextArea
 * Логгирует сообщения в файл
 */
public class MainViewController implements Initializable, EventHandlerController.TaskErrorHandler, EventHandlerController.TaskMessageHandler {	
    @FXML
    protected ComboBox<String> cmbxServersName;
    @FXML
    protected BorderPane rootPane; 
    @FXML
    protected HBox hbooxExchangeInfo, hbooxAccount;  
    @FXML
    protected SplitPane splitpane;     
    @FXML
    protected TextArea textAreaLog; 
	@FXML
	protected Hyperlink linkUpdateExchangeInfo, linkGetTickers;
	
	@FXML
	private AnchorPane summaryPaneContainer;

	@FXML
	private AnchorPane tickersPaneContainer;

	TableMarketSummaryController tableMarketSummaryController;
	TableTickersController tableTickersController;
    
    protected Timeline timelineTickers, timelineServertime; 
      
    private EventHandlerController eventHandlerController;
    
    protected String selectedServer;
    private File logFile;  
    private static final int MAX_LOG_LENGTH = 1000;
    
    // Метод для получения имени файла на основе текущей даты и времени
    public static String generateFileName() {
        // Получаем путь к директории проекта (рабочая директория)
        String projectDir = System.getProperty("user.dir");

        // Создаем путь к папке логов (src/log/)
        String logDir = Paths.get(projectDir, "src", "log").toString();
        
        // Форматирование текущей даты и времени (например, "2024-11-11_16-30-45.txt")
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String dateStr = sdf.format(new Date());
        
        // Создаем путь к файлу с логом
        String fileName = "log_" + dateStr + ".txt";
        // Возвращаем полный путь к файлу
        return Paths.get(logDir, fileName).toString();
    }

    public void logMessage(boolean isError, String message) {
        if (message == null) message = "";

        // Сначала записываем лог в файл (это можно делать в любом потоке)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            String shortenedMessage = message.substring(0, Math.min(150, message.length()));
            writer.write(shortenedMessage);
            writer.newLine();
        } catch (IOException e) {
            String errorMessage = AppMessage.ERROR_FILE.getMessage() + e.getMessage();
            String finalErrorMessage = errorMessage;
            Platform.runLater(() -> textAreaLog.appendText(finalErrorMessage + "\n"));
        }

        // Работа с UI — только через JavaFX Application Thread
        String finalMessage = message;
        Platform.runLater(() -> {
            textAreaLog.appendText(finalMessage + "\n");

            // Ограничиваем размер текста в TextArea
            String fullText = textAreaLog.getText();
            if (fullText.length() > MAX_LOG_LENGTH) {
                int excess = fullText.length() - MAX_LOG_LENGTH;

                // Находим ближайший перенос строки после позиции excess
                int cutIndex = fullText.indexOf('\n', excess);
                if (cutIndex == -1 || cutIndex >= fullText.length() - 1) {
                    cutIndex = fullText.length() - MAX_LOG_LENGTH;
                    if (cutIndex < 0) cutIndex = 0;
                }

                String trimmed = fullText.substring(cutIndex);
                textAreaLog.setText(trimmed);
            }
        });
    }
            
    // Метод, который будет вызываться при смене выбора сервера
    private void onServerChanged(String selectedServer) {
        selectedServer = cmbxServersName.getSelectionModel().getSelectedItem();        
        logMessage(false, AppMessage.MSG_CHOISE_SERVER.getMessage() + selectedServer);
    }
          
    
    
    //Инициализация интерфейса
   	public void initialize(URL arg0, ResourceBundle arg1) {
   		
   		try {
   		    // Загрузка TableMarketSummary.fxml
   		    FXMLLoader summaryLoader = new FXMLLoader(getClass().getResource(AppUrl.URL_TABLE_MARKET_SUMMARY.getURL()));
   		    AnchorPane summaryContent = summaryLoader.load();
   		    tableMarketSummaryController = summaryLoader.getController();
   		    summaryPaneContainer.getChildren().setAll(summaryContent);
   		    AnchorPane.setTopAnchor(summaryContent, 0.0);
   		    AnchorPane.setBottomAnchor(summaryContent, 0.0);
   		    AnchorPane.setLeftAnchor(summaryContent, 0.0);
   		    AnchorPane.setRightAnchor(summaryContent, 0.0);

   		    // Загрузка TableTickers.fxml
   		    FXMLLoader tickersLoader = new FXMLLoader(getClass().getResource(AppUrl.URL_TABLE_TICKERS.getURL()));
   		    AnchorPane tickersContent = tickersLoader.load();
   		    tableTickersController = tickersLoader.getController();
   		    tickersPaneContainer.getChildren().setAll(tickersContent);
   		    AnchorPane.setTopAnchor(tickersContent, 0.0);
   		    AnchorPane.setBottomAnchor(tickersContent, 0.0);
   		    AnchorPane.setLeftAnchor(tickersContent, 0.0);
   		    AnchorPane.setRightAnchor(tickersContent, 0.0);

   		} catch (IOException e) {
   		    e.printStackTrace();
   		}	
   		
    	// Получаем имя файла и cоздаем объект File для указанного имени Log
        String fileName = generateFileName();
        logFile = new File(fileName);
                         
        cmbxServersName.getItems().setAll(PrivateConfig.BASE_WS_API_URL, PrivateConfig.BASE_WS_API_URL);
        cmbxServersName.getSelectionModel().select(1);
        selectedServer = cmbxServersName.getSelectionModel().getSelectedItem();            
       
        textAreaLog.setEditable(false);
       	logMessage(false, AppMessage.MSG_START_LOG + fileName);      	       	                              
   	}   
    
    public void initAfterFXML() {
       	// Инициализация EventHandlerController с передачей текущего экземпляра
        this.eventHandlerController = new EventHandlerController(this, this, this);
        
        tableMarketSummaryController.setService(eventHandlerController.getServiceMarketSummary());
        tableTickersController.setService(eventHandlerController.getServiceTicker());
        tableTickersController.setMessageHandler(this);
        tableTickersController.setErrorHandler(this); 
        
     // Добавляем слушатель
        cmbxServersName.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
            	selectedServer = cmbxServersName.getSelectionModel().getSelectedItem(); 
                onServerChanged(newValue); // Вызываем метод при смене
                eventHandlerController.handleEventAction("connectDB");
            }
        });    
        
     eventHandlerController.handleEventAction("startup");   
    }
  
    @FXML    
    private void handleUpdateExchangeInfo(ActionEvent event) { 
	    eventHandlerController.handleEventAction("clickUpdateExchangeInfo");    
    } 
    
    @FXML   
    private void handleOpenPortfolio(ActionEvent event) { 
	    eventHandlerController.handleEventAction("clickOpenPortfolio");    
    } 
    
    @FXML   
    private void handleSavePortfolio(ActionEvent event) { 
	    eventHandlerController.handleEventAction("clickSavePortfolio");    
    } 
    
    @FXML   
    private void handleResetPortfolio(ActionEvent event) {    	
    	eventHandlerController.handleEventAction("clickResetPortfolio");     	
    }    
    
    @FXML
    private void handleGetTickers() {
	    eventHandlerController.handleEventAction("clickGetTicker");    
    }            
           
    // При закрытии программы
	public void shutdown() {	
		if (eventHandlerController != null) {
			eventHandlerController.shutdown(); // вызовет отключение БД после остановки задач
		}
		if (timelineTickers != null)
			timelineTickers.stop();
		if (timelineServertime != null)
			timelineServertime.stop();	
	}

	@Override
	//Реализация интерфейса onError из EventHandlerController
	public void onError(Exception e) {
		try {
	        logMessage(true, e.getMessage());
	    } catch (Exception innerException) {
	        // Логируем внутренние исключения, если это необходимо
	        logMessage(true, innerException.getMessage());
	    }
	}
	
	@Override
	//Реализация интерфейса onMessage из EventHandlerController
	public void onMessage(String message) {
			 logMessage(false, message);		
	}

	public void setTableMarketSummaryController(TableMarketSummaryController controller) {
	    this.tableMarketSummaryController = controller;
	}

	public void setTableTickersController(TableTickersController controller) {
	    this.tableTickersController = controller;
	}
	
	public TableMarketSummaryController getTableeMarketSummaryController() {
	    return tableMarketSummaryController;
	}
	
	public TableTickersController getTableTickersController() {
	    return tableTickersController;
	}


	
}
