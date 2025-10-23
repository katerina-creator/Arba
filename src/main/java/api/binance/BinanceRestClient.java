package main.java.api.binance;

import com.binance.connector.client.impl.SpotClientImpl;
import main.java.application.AppMessage;
import main.java.application.PrivateConfig;
import main.java.controllers.EventHandlerController.TaskErrorHandler;
import main.java.controllers.EventHandlerController.TaskMessageHandler;
import main.java.models.ExchangeInfo;
import main.java.models.Ticker;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class BinanceRestClient {

    private final SpotClientImpl client;
    private final TaskMessageHandler messageHandler;
    private final TaskErrorHandler errorHandler;

    public BinanceRestClient(TaskMessageHandler messageHandler, TaskErrorHandler errorHandler) {
        this.messageHandler = messageHandler;
        this.errorHandler = errorHandler;
        this.client = new SpotClientImpl(PrivateConfig.API_KEY, PrivateConfig.SECRET_KEY);
    }

    /**
     * Универсальный метод получения свечей по REST API
     */
    public List<JSONArray> getKlines(String symbol, String interval, int limit, long startTime, long endTime) {
        Map<String, Object> params = new HashMap<>();
        params.put("symbol", symbol);
        params.put("interval", interval);
        params.put("limit", limit);
        params.put("startTime", startTime);
        params.put("endTime", endTime);

        try {
            String result = client.createMarket().klines(params);
            JSONArray array = new JSONArray(result);

            List<JSONArray> resultList = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                resultList.add(array.getJSONArray(i));
            }

            messageHandler.onMessage(String.format(AppMessage.MSG_SERVER_KLINES_FETCH_SUCCESS.getMessage(), resultList.size(), symbol));
            return resultList;

        } catch (Exception e) {
            messageHandler.onMessage(String.format(AppMessage.ERROR_SERVER_REQUEST_KLINES_FETCH.getMessage(), symbol, e.getMessage()));
            errorHandler.onError(e);
            return Collections.emptyList();
        }
    }

    /**
     * Обёртка: получить данные с начала текущего года
     */
    public List<JSONArray> getKlines(String symbol, String interval, int limit) {
        LocalDate startOfYear = LocalDate.of(LocalDate.now().getYear(), 1, 1);
        long startTime = startOfYear.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long endTime = Instant.now().toEpochMilli();

        return getKlines(symbol, interval, limit, startTime, endTime);
    }

    /**
     * Загрузить все свечи с указанного времени до текущего дня (разбиение по чанкам по 1000)
     */
    public List<JSONArray> getKlinesSince(String symbol, String interval, long fromTime) {
        List<JSONArray> allKlines = new ArrayList<>();
        long oneDay = TimeUnit.DAYS.toMillis(1);
        int limit = 1000;
        long endTime = Instant.now().toEpochMilli();

        while (fromTime < endTime) {
            long chunkEnd = Math.min(fromTime + limit * oneDay, endTime);
            List<JSONArray> chunk = getKlines(symbol, interval, limit, fromTime, chunkEnd);
            if (chunk.isEmpty()) break;

            allKlines.addAll(chunk);
            fromTime = chunk.get(chunk.size() - 1).getLong(0) + oneDay;
        }

        return allKlines;
    }

    /**
     * Получение тикеров через REST
     */
    public CompletableFuture<List<Ticker>> getTicker(String[] symbols) {
        return CompletableFuture.supplyAsync(() -> {
            List<Ticker> result = new ArrayList<>();

            for (String symbol : symbols) {
                try {
                    Map<String, Object> params = new HashMap<>();
                    params.put("symbol", symbol);

                    String jsonStr = client.createMarket().ticker24H(params);
                    JSONObject json = new JSONObject(jsonStr);

                    Ticker ticker = new Ticker();
                    ticker.fromJson(json);
                    result.add(ticker);

                } catch (Exception e) {
                    messageHandler.onMessage(String.format(AppMessage.ERROR_SERVER_REQUEST_TICKET.getMessage(), symbol, e.getMessage()));
                    errorHandler.onError(e);
                }
            }

            return result;
        });
    }

	public CompletableFuture<ExchangeInfo> getExchangeInfo() {
		return CompletableFuture.supplyAsync(() -> {
	        try {
	            String response = client.createMarket().exchangeInfo(new HashMap<>());
	            JSONObject json = new JSONObject(response);
	            return new ExchangeInfo(json);
	        } catch (Exception e) {
	            messageHandler.onMessage(String.format(AppMessage.ERROR_SERVER.getMessage() + " %s", e.getMessage()));
	            errorHandler.onError(e);
	            return null;
	        }
	    });
	}
}
