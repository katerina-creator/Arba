package main.java.models.handlers;

import org.json.JSONArray;
import org.json.JSONObject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.models.Ticker;

public class TickerHandler implements ApiResponseHandler<ObservableList<Ticker>> {
	
	ObservableList<Ticker> tickerList = FXCollections.observableArrayList();
	 
    @Override
    public ObservableList<Ticker> handleResponse(JSONObject jsonResponse) {
		    	// Извлекаем 'result'
    			JSONArray resultArray = jsonResponse.getJSONArray("result");
    			tickerList = getTickerList(resultArray);
    			// Возвращаем в виде TreeSet
		        return tickerList;		       
    }
    
    //Создает из result JSON
    private ObservableList<Ticker> getTickerList(JSONArray resultArray ){
    	ObservableList<Ticker> tickerList = FXCollections.observableArrayList();

         // Заполняем объектами Ticker
         for (int i = 0; i < resultArray.length(); i++) {
             JSONObject tickerJson = resultArray.getJSONObject(i);
             Ticker ticker = new Ticker();
             ticker.fromJson(tickerJson);
             tickerList.add(ticker);
         }
    	return  tickerList;
    }
}