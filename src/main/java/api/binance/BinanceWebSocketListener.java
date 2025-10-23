package main.java.api.binance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.json.JSONArray;
import org.json.JSONObject;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.application.AppMessage;
import main.java.controllers.EventHandlerController.TaskErrorHandler;
import main.java.controllers.EventHandlerController.TaskMessageHandler;
import main.java.models.Ticker;
import main.java.models.listener.TickerUpdateListener;


public class BinanceWebSocketListener implements TickerUpdateListener {

	private final List<Ticker> bufferedTickers = Collections.synchronizedList(new ArrayList<>());
	private final ScheduledExecutorService throttleExecutor = Executors.newSingleThreadScheduledExecutor();
	private volatile boolean scheduled = false;

	private final ObservableList<Ticker> tickerList = FXCollections.observableArrayList();
	private volatile List<Ticker> lastTickerSnapshot = List.of();
	
    private final TaskMessageHandler messageHandler;
    private final TaskErrorHandler errorHandler;

    public BinanceWebSocketListener(TaskMessageHandler messageHandler,
                                    TaskErrorHandler errorHandler) {
        this.messageHandler = messageHandler;
        this.errorHandler = errorHandler;
    }

    public void onText(String text) {
    
        try {
            JSONArray dataArray = new JSONArray(text); // ← напрямую парсим как массив
            List<Ticker> tickers = new ArrayList<>();
            for (int i = 0; i < dataArray.length(); i++) {
                try {
                    JSONObject obj = dataArray.getJSONObject(i);
                    Ticker ticker = new Ticker().fromJson(obj);
                    tickers.add(ticker);
                } catch (Exception ex) {
                    errorHandler.onError(new RuntimeException(AppMessage.ERROR_PARSING_TICKER.getMessage() + ex.getMessage(), ex));
                }
            }
            if (!tickers.isEmpty()) {
                onTickersUpdate(tickers);
            }
        } catch (Exception e) {
            errorHandler.onError(new RuntimeException(AppMessage.ERROR_PARSING_TICKERARR.getMessage() + e.getMessage(), e));
        }
    }


    @Override
    public void onTickersUpdate(List<Ticker> tickers) {
        //messageHandler.onMessage("Тикеров для обновления " + tickers.size());
        bufferedTickers.addAll(tickers);

        if (!scheduled) {
            scheduled = true;

            throttleExecutor.schedule(() -> {
                List<Ticker> toProcess;

                synchronized (bufferedTickers) {
                    toProcess = new ArrayList<>(bufferedTickers);
                    bufferedTickers.clear();
                }

                // 🔥 Сохраняем snapshot сразу (вне UI потока!)
                lastTickerSnapshot = List.copyOf(toProcess);

                if (!toProcess.isEmpty()) {
                    Platform.runLater(() -> {
                        for (Ticker incoming : toProcess) {
                            boolean found = false;
                            for (int i = 0; i < tickerList.size(); i++) {
                                Ticker existing = tickerList.get(i);
                                if (existing.getSymbol().equals(incoming.getSymbol())) {
                                    tickerList.set(i, incoming);
                                    found = true;
                                    break;
                                }
                            }
                            if (!found) {
                                tickerList.add(incoming);
                            }
                        }
                    });
                }

                scheduled = false;
            }, 1000, TimeUnit.MILLISECONDS);
        }
    }




    public List<Ticker> getTickerList() {
        //messageHandler.onMessage("📤 getTickerList() → " + (lastTickerSnapshot == null ? "null" : lastTickerSnapshot.size()));
        return lastTickerSnapshot;
    }
}

