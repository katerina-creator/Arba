package main.java.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import main.java.models.MarketSummaryRow;
import main.java.service.ServiceMarketSummary;


public class TableMarketSummaryController  extends TableViewController<MarketSummaryRow>{

	 @FXML
	    private TableView<MarketSummaryRow> tableMarketSummary;

	 @FXML
	    public void initialize() {
	        setTableView(tableMarketSummary); // 💡 это свяжет tableView из суперкласса
	        try {
	            initializeTable(); // ✅ вызываем явно
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	 
	    public TableMarketSummaryController() {
	        // обязательно public и без параметров
	    }
	 
	  public TableMarketSummaryController(TableView<MarketSummaryRow> tableView) {
			super(tableView);
		}

    // Инициализируем колонки и привязываем список
    public void initializeTable() {
    	tableMarketSummary.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN); // удобно по ширине
    	tableMarketSummary.getColumns().clear(); // 💥 удалить все старые столбцы
    	
        TableColumn<MarketSummaryRow, String> paramCol = new TableColumn<>("Параметр");
        paramCol.setCellValueFactory(new PropertyValueFactory<>("parameter"));

        TableColumn<MarketSummaryRow, String> valueCol = new TableColumn<>("Значение");
        valueCol.setCellValueFactory(new PropertyValueFactory<>("value"));
        
        tableMarketSummary.getColumns().setAll(paramCol, valueCol);
    }

    public void refreshTable() {
        refreshTableData(); // метод из TableViewController
    }

	public void setService(ServiceMarketSummary serviceMarketSummary) {
		super.setService(serviceMarketSummary);	
	}
    
}
