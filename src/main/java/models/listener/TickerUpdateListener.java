package main.java.models.listener;

import java.util.List;

import main.java.models.Ticker;

public interface TickerUpdateListener {
    void onTickersUpdate(List<Ticker> tickers);
}