package main.java.controllers;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.stream.Stream;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.util.Callback;
import main.java.models.Ticker;
import main.java.service.ServiceTicker;

public class TableTickersController extends TableViewController<Ticker> {
	
    @FXML
    private TableView<Ticker> tableTickers;

    @FXML
    public void initialize() throws SQLException, IOException {
        setTableView(tableTickers); // 💡 это свяжет tableView из суперкласса       
        tableTickers.setStyle("-fx-font-size: 10px;");       
        initializeTable(); // ✅ вызываем явно
    }
    
    public TableTickersController() {
    	 // обязательно public и без параметров
	}
	  
	 public TableTickersController(TableView<Ticker> tableView) {
			super(tableView);
	}
	
	public void initializeTable() throws SQLException, IOException {
		   // Получаем доступ к TableView из родительского класса
		    tableTickers = super.getTableView();

		    // Инициализация столбцов только один раз
		    if (tableTickers.getColumns().isEmpty()) {	
		    			   		    			    	
		        TableColumn<Ticker, BigDecimal> clmnTickerVolume = new TableColumn<>("Объём");	
		        TableColumn<Ticker, String> clmnSymbol = new TableColumn<>("Символ");
		        TableColumn<Ticker, BigDecimal> clmnPrice= new TableColumn<>("Цена");
		        TableColumn<Ticker, BigDecimal> clmnTickerPriceChangePercent = new TableColumn<>("Тренд");	
		        TableColumn<Ticker, BigDecimal> clmnWeightedAvgPrice = new TableColumn<>("Средневз.цена");	        
		        TableColumn<Ticker, BigDecimal> clmnDifference = new TableColumn<>("Перекуп");
		        TableColumn<Ticker, BigDecimal> clmnTickerSMA = new TableColumn<>("SMA");	
		        TableColumn<Ticker, BigDecimal> clmnTickerRSI = new TableColumn<>("RSI");	
		        TableColumn<Ticker, BigDecimal> clmnTickerMACD = new TableColumn<>("MACD");
		        TableColumn<Ticker, BigDecimal> clmnTickerMACDSignal = new TableColumn<>("MACDSignal");
		        TableColumn<Ticker, BigDecimal> clmnTickerATR = new TableColumn<>("ATR");
		        
		        TableColumn<Ticker, BigDecimal> clmnTickerBBUpper = new TableColumn<>("BBUpper");
		        TableColumn<Ticker, BigDecimal> clmnTickerBBMiddle = new TableColumn<>("BBMiddle");
		        TableColumn<Ticker, BigDecimal> clmnTickerBBLower = new TableColumn<>("BBLower");	 
		       	
		        clmnSymbol.setCellValueFactory(new PropertyValueFactory<>("symbol"));
		        clmnSymbol.setCellFactory(new TextWrappingCellFactory<>());

		        //Колонки по цене
		        clmnPrice.setCellValueFactory(new PropertyValueFactory<>("lastPrice"));
		        clmnPrice.setCellFactory(column -> new TableCell<>() {
		            protected void updateItem(BigDecimal value, boolean empty) {
		                super.updateItem(value, empty);
		                if (!(empty || value == null)) {
		                	 int scale = value.compareTo(new BigDecimal("1")) >= 0 ? 2 : 6;
		                     setText(String.format("%,.0" + scale + "f", value));
		                } else {
		                    setText(null);
		                }
		            }
		        });
		        
		        clmnWeightedAvgPrice.setCellValueFactory(new PropertyValueFactory<>("weightedAvgPrice"));
		        clmnWeightedAvgPrice.setCellFactory(column -> new TableCell<>() {	  
		            protected void updateItem(BigDecimal value, boolean empty) {
		                super.updateItem(value, empty);
		                if (!(empty || value == null)) {
		                	 int scale = value.compareTo(new BigDecimal("1")) >= 0 ? 2 : 6;
		                     setText(String.format("%,.0" + scale + "f", value));
		                } else {
		                    setText(null);
		                }
		            }
		        });


		        // Установка CellFactory для форматирования значения
		        clmnTickerVolume.setCellFactory(column -> new TableCell<>() {
		            protected void updateItem(BigDecimal value, boolean empty) {
		                super.updateItem(value, empty);
		                if (!(empty || value == null)) {
		                    setText(String.format("%,.2f", value));
		                } else {
		                    setText(null);
		                }
		            }
		        });

		        
		        // Изменение цены в %
		        clmnTickerPriceChangePercent.setCellValueFactory(new PropertyValueFactory<>("priceChangePercent"));
		        clmnTickerPriceChangePercent.setCellFactory(column -> new TableCell<Ticker, BigDecimal>() {
		            protected void updateItem(BigDecimal value, boolean empty) {
		                super.updateItem(value, empty);

		                if (empty || value == null) {
		                    // Если ячейка пустая или значение null
		                    setText(null);
		                    getStyleClass().removeAll("positive-cell", "negative-cell");
		                } else {
		                    // Форматируем текст как процент с двумя знаками после запятой
		                    setText(String.format("%.2f%%", value));

		                    // Применяем стили в зависимости от значения
		                    if (value.compareTo(BigDecimal.ZERO) > 0) {
		                        getStyleClass().removeAll("negative-cell");
		                        getStyleClass().add("positive-cell");
		                    } else {
		                        getStyleClass().removeAll("positive-cell");
		                        getStyleClass().add("negative-cell");
		                    }
		                }
		            }
		        });
		        
		        //Колонки по объему
		        clmnTickerVolume.setCellValueFactory(new PropertyValueFactory<>("volume"));
		        // Установка CellFactory для форматирования значения
		        clmnTickerVolume.setCellFactory(column -> new TableCell<>() {
		            protected void updateItem(BigDecimal value, boolean empty) {
		                super.updateItem(value, empty);
		                if (!(empty || value == null)) {		              
		                    setText(String.format("%.2f", value));
		                }
		            }
		        });
		        		  
		        //Колонка перекупленности-перепроданности
		        clmnDifference.setCellValueFactory(cellData -> {
		            Ticker ticker = cellData.getValue();
		            if (ticker.getLastPrice() != null && ticker.getWeightedAvgPrice() != null) {
		            	return new ReadOnlyObjectWrapper<>(ticker.calculatedDifference());
		            } else {
		                return new ReadOnlyObjectWrapper<>(null);
		            }
		        });		        
		        
		        clmnDifference.setCellFactory(column -> new TableCell<>() {
		            protected void updateItem(BigDecimal value, boolean empty) {
		                super.updateItem(value, empty);

		                if (!(empty || value == null)) {		                    
		                    // Форматируем как процент с двумя знаками после запятой
		                    setText(String.format("%.2f%%", value));

		                    // Если значение превышает 10%, окрашиваем в красный
		                    if (value.compareTo(BigDecimal.valueOf(10)) > 0) {
		                    	getStyleClass().removeAll("positive-cell");
			                    getStyleClass().add("negative-cell");
		                    } else {
		                        getStyleClass().removeAll("negative-cell");
		                        getStyleClass().add("positive-cell");
		                    }
		                }
		            }
		        });
		        clmnDifference.setComparator(Comparator.nullsLast(Comparator.naturalOrder()));
		        clmnDifference.setSortable(true);
		        
		        
		     // Колонка для отображения SMA (Simple Moving Average)
		        clmnTickerSMA.setCellValueFactory(cellData -> cellData.getValue().smaProperty());

		        clmnTickerSMA.setCellFactory(column -> new TableCell<>() {
		            protected void updateItem(BigDecimal value, boolean empty) {
		                super.updateItem(value, empty);
		                if (!(empty || value == null)) {
		                	 int scale = value.compareTo(new BigDecimal("1")) >= 0 ? 2 : 6;
		                     setText(String.format("%,.0" + scale + "f", value));
		                } else {
		                    setText(null);
		                }
		            }
		        });
		        
		        // Колонка для отображения RSI
		        clmnTickerRSI.setCellValueFactory(cellData ->
		        new ReadOnlyObjectWrapper<>(cellData.getValue().calculateRSI(14)));

		        clmnTickerRSI.setCellFactory(column -> new TableCell<>() {
		        @Override
		        protected void updateItem(BigDecimal value, boolean empty) {
		            super.updateItem(value, empty);
		            if (empty || value == null) {
		                setText(null);
		            } else {
		                int scale = value.compareTo(new BigDecimal("1")) >= 0 ? 2 : 6;
		                setText(String.format("%,.0" + scale + "f", value));
		            }
		        }
		        });
		        
		        // Колонка для отображения MACD
		        clmnTickerMACD.setCellValueFactory(cellData ->
		        new ReadOnlyObjectWrapper<>(cellData.getValue().calculateMACD()));

			    clmnTickerMACD.setCellFactory(column -> new TableCell<>() {
			        @Override
			        protected void updateItem(BigDecimal value, boolean empty) {
			            super.updateItem(value, empty);
			            if (empty || value == null) {
			                setText(null);
			            } else {
			                int scale = value.compareTo(new BigDecimal("1")) >= 0 ? 2 : 6;
			                setText(String.format("%,.0" + scale + "f", value));
			            }
			        }
			    });
		    
			    // Колонка для отображения MACDSignal
			    clmnTickerMACDSignal.setCellValueFactory(cellData ->
			    new ReadOnlyObjectWrapper<>(cellData.getValue().calculateMACDSignal()));
	
				clmnTickerMACDSignal.setCellFactory(column -> new TableCell<>() {
				    @Override
				    protected void updateItem(BigDecimal value, boolean empty) {
				        super.updateItem(value, empty);
				        if (empty || value == null) {
			                setText(null);
			            } else {
			                int scale = value.compareTo(new BigDecimal("1")) >= 0 ? 2 : 6;
			                setText(String.format("%,.0" + scale + "f", value));
			            }
				    }
				});
				
				// Колонка для отображения ATR
				clmnTickerATR.setCellValueFactory(cellData ->
			    new ReadOnlyObjectWrapper<>(cellData.getValue().calculateATR(14)));

				clmnTickerATR.setCellFactory(column -> new TableCell<>() {
				    @Override
				    protected void updateItem(BigDecimal value, boolean empty) {
				        super.updateItem(value, empty);
				        if (empty || value == null) {
			                setText(null);
			            } else {
			                int scale = value.compareTo(new BigDecimal("1")) >= 0 ? 2 : 6;
			                setText(String.format("%,.0" + scale + "f", value));
			            }
				    }
				});

				
				clmnTickerBBUpper.setCellValueFactory(cellData ->
			    new ReadOnlyObjectWrapper<>(cellData.getValue().calculateBollingerBands(20)[0]));

				clmnTickerBBMiddle.setCellValueFactory(cellData ->
				    new ReadOnlyObjectWrapper<>(cellData.getValue().calculateBollingerBands(20)[1]));
	
				clmnTickerBBLower.setCellValueFactory(cellData ->
				    new ReadOnlyObjectWrapper<>(cellData.getValue().calculateBollingerBands(20)[2]));

				Stream.of(clmnTickerBBUpper, clmnTickerBBMiddle, clmnTickerBBLower).forEach(column -> {
				    column.setCellFactory(col -> new TableCell<>() {
				        @Override
				        protected void updateItem(BigDecimal value, boolean empty) {
				            super.updateItem(value, empty);
				            if (empty || value == null) {
				                setText(null);
				            } else {
				                int scale = value.compareTo(new BigDecimal("1")) >= 0 ? 2 : 6;
				                setText(String.format("%,.0" + scale + "f", value));
				            }
				        }
				    });
				});
	        		        
		        tableTickers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

		        // Добавление столбцов в TableView
		        tableTickers.getColumns().addAll(
		        		 clmnSymbol, clmnPrice, clmnTickerPriceChangePercent, clmnWeightedAvgPrice, clmnTickerVolume, 
		        		clmnDifference, clmnTickerSMA, clmnTickerRSI, clmnTickerMACD, clmnTickerMACDSignal, clmnTickerATR,
		        		clmnTickerBBUpper, clmnTickerBBMiddle, clmnTickerBBLower
		        );			       

		    }		
		    
		    
		    
	    }
	
	
	 public void refreshTable() {
	        Platform.runLater(() -> {
	            tableTickers.refresh();
	        });
	  }
	 
	 public class TextWrappingCellFactory<T> implements Callback<TableColumn<T, String>, TableCell<T, String>> {
		    public TableCell<T, String> call(TableColumn<T, String> param) {
		        return new TableCell<>() {
		            private final Text text;

		            {
		                text = new Text();
		                text.wrappingWidthProperty().bind(param.widthProperty()); // Привязка ширины текста к ширине колонки
		                text.setStyle("-fx-text-alignment: justify;"); // Выровнять текст (опционально)
		                setGraphic(text);
		            }

		            protected void updateItem(String item, boolean empty) {
		                super.updateItem(item, empty);
		                if (empty || item == null) {
		                    text.setText(null);
		                } else {
		                    text.setText(item);
		                }
		            }
		        };
		    }
		}
	 
	 
	 public void sortByDifferenceColumn() {
		    for (TableColumn<Ticker, ?> column : tableTickers.getColumns()) {
		        if ("Перекуп".equals(column.getText())) {
		            column.setSortType(TableColumn.SortType.DESCENDING);
		            tableTickers.getSortOrder().setAll(column);
		            tableTickers.sort();
		            break;
		        }
		    }
		}


	public void setService(ServiceTicker serviceTicker) {
		super.setService(serviceTicker);			
	}	    
	
}
