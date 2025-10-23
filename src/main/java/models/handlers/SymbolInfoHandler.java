package main.java.models.handlers;

import org.json.JSONArray;
import org.json.JSONObject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.models.SymbolInfo;

public class SymbolInfoHandler implements ApiResponseHandler<ObservableList<SymbolInfo>> {
	
	ObservableList<SymbolInfo> symbolInfoSet = FXCollections.observableArrayList();
	 
	@Override
	public 	ObservableList<SymbolInfo> handleResponse(JSONObject jsonResponse) {
    	// Извлекаем 'symbols'
		JSONArray resultArray = jsonResponse.getJSONArray("symbols");
		symbolInfoSet = getObservableList(resultArray);
		// Возвращаем в виде TreeSet
        return symbolInfoSet;	
	}

	private ObservableList<SymbolInfo> getObservableList(JSONArray resultArray) {
		ObservableList<SymbolInfo> symbolInfoSet =  FXCollections.observableArrayList();

        // Заполняем TreeSet объектами SymbolInfo
        for (int i = 0; i < resultArray.length(); i++) {
            JSONObject symbolInfoJson = resultArray.getJSONObject(i);
            SymbolInfo symbolInfo = new SymbolInfo(symbolInfoJson);
            symbolInfoSet.add(symbolInfo);
        }

		return symbolInfoSet;
	}

}
