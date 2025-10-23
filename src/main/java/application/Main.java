package main.java.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import main.java.controllers.MainViewController;
import main.java.controllers.TableMarketSummaryController;
import main.java.controllers.TableTickersController;


public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		try {
			
			Class.forName("com.mysql.cj.jdbc.Driver");
			   
        	// Создание корневого узла и отображение сцены
			FXMLLoader loader = new FXMLLoader(getClass().getResource(AppUrl.URL_MAINVIEW.getURL()));
			Parent root = loader.load();
	      						
			Scene scene = new Scene(root,1000,600);
			scene.getStylesheets().add(getClass().getResource(AppUrl.URL_STYLE.getURL()).toExternalForm());
			primaryStage.setScene(scene);
			
			// Отключение стандартного заголовка окна
	        primaryStage.initStyle(StageStyle.DECORATED);
	        
	        Rectangle2D screenSize = Screen.getPrimary().getVisualBounds();
	        primaryStage.setWidth(screenSize.getWidth());
	        primaryStage.setHeight(screenSize.getHeight());
	        
			primaryStage.show();
			
		     // Получение контроллера, связанного с файлоStage primaryStageм FXML
	        MainViewController controller = loader.getController();
	        controller.initAfterFXML();
	        
            // Добавление обработчика событий закрытия окна
            primaryStage.setOnCloseRequest(event -> {
                // Выполните необходимые действия перед закрытием программы
                controller.shutdown(); // Например, вызов метода shutdown в вашем контроллере
            });
	        
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}

	 