package main.java.database.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.database.DatabaseManager;
import main.java.database.SqlFileLoader;
import main.java.models.IndicatorEntry;
import main.java.models.SymbolInfo;
import main.java.models.Ticker;

public class DatabaseServiceTicker  implements  DatabaseService<Ticker>{
	private DatabaseManager dbManager;
	
	public DatabaseServiceTicker(DatabaseManager dbManager) {
		this.dbManager = dbManager;
	}
	
	@Override
	public List<Ticker> getAll() throws SQLException, IOException {
	    String sql = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_TICKERS.getURL());

	    return dbManager.withConnection(conn -> {
	        try (PreparedStatement stmt = conn.prepareStatement(sql);
	             ResultSet rs = stmt.executeQuery()) {

	            List<Ticker> tickers = new ArrayList<>();
	            while (rs.next()) {
	                Ticker t = new Ticker();
	                t.setSymbol(rs.getString("symbol"));
	                t.setPriceChange(rs.getBigDecimal("price_change"));
	                t.setPriceChangePercent(rs.getBigDecimal("price_change_percent"));
	                t.setWeightedAvgPrice(rs.getBigDecimal("weighted_avg_price"));
	                t.setOpenPrice(rs.getBigDecimal("open_price"));
	                t.setHighPrice(rs.getBigDecimal("high_price"));
	                t.setLowPrice(rs.getBigDecimal("low_price"));
	                t.setLastPrice(rs.getBigDecimal("last_price"));
	                t.setVolume(rs.getBigDecimal("volume"));
	                t.setQuoteVolume(rs.getBigDecimal("quote_volume"));
	                t.setOpenTime(rs.getLong("open_time"));
	                t.setCloseTime(rs.getLong("close_time"));
	                t.setFirstId(rs.getInt("first_id"));
	                t.setLastId(rs.getInt("last_id"));
	                t.setTradeCount(rs.getInt("trade_count"));

	                // Загружаем индикаторы, если они есть
	                BigDecimal sma20 = rs.getBigDecimal("sma_20");
	                if (sma20 != null) {
	                    IndicatorEntry indicators = new IndicatorEntry(
	                        t.getSymbol(),
	                        "1m", // или можно взять из rs.getString("timeframe") если добавлено
	                        t.getCloseTime(),
	                        sma20,
	                        rs.getBigDecimal("sma_50"),
	                        rs.getBigDecimal("rsi_14"),
	                        rs.getBigDecimal("macd"),
	                        rs.getBigDecimal("macd_signal"),
	                        rs.getBigDecimal("bb_upper"),
	                        rs.getBigDecimal("bb_middle"),
	                        rs.getBigDecimal("bb_lower"),
	                        rs.getBigDecimal("atr_14"),
	                        rs.getBigDecimal("diff_percent")
	                    );
	                    t.setIndicatorEntry(indicators);
	                }

	                tickers.add(t);
	            }

	            return tickers;
	        }
	    });
	}

	@Override
	public long update(List<Ticker> data) throws SQLException, IOException {
	    String sql = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_TICKER.getURL());

	    return dbManager.withConnection(conn -> {
	        conn.setAutoCommit(true); // Автоматический коммит

	        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
	            for (Ticker ticker : data) {
	                int i = 1;
	                stmt.setString(i++, ticker.getSymbol());
	                stmt.setBigDecimal(i++, ticker.getPriceChange());
	                stmt.setBigDecimal(i++, ticker.getPriceChangePercent());
	                stmt.setBigDecimal(i++, ticker.getWeightedAvgPrice());
	                stmt.setBigDecimal(i++, ticker.getOpenPrice());
	                stmt.setBigDecimal(i++, ticker.getHighPrice());
	                stmt.setBigDecimal(i++, ticker.getLowPrice());
	                stmt.setBigDecimal(i++, ticker.getLastPrice());
	                stmt.setBigDecimal(i++, ticker.getVolume());
	                stmt.setBigDecimal(i++, ticker.getQuoteVolume());
	                stmt.setLong(i++, ticker.getOpenTime());
	                stmt.setLong(i++, ticker.getCloseTime());
	                stmt.setInt(i++, ticker.getFirstId());
	                stmt.setInt(i++, ticker.getLastId());
	                stmt.setInt(i++, ticker.getTradeCount());

	                stmt.addBatch();
	            }

	            int[] results = stmt.executeBatch();
	            return Arrays.stream(results)
	                         .filter(r -> r != Statement.EXECUTE_FAILED)
	                         .count();
	        }
	    });
	}

	public List<Ticker> getTikersForUpdate()  throws SQLException, IOException  {
		String sql = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_TICKERS.getURL());

	    return dbManager.withConnection(conn -> {
	        try (PreparedStatement stmt = conn.prepareStatement(sql);
	             ResultSet rs = stmt.executeQuery()) {

	            List<Ticker> tickers = new ArrayList<>();
	            while (rs.next()) {
	                Ticker t = new Ticker();
	                t.setSymbol(rs.getString("symbol"));
	                t.setPriceChange(rs.getBigDecimal("price_change"));
	                t.setPriceChangePercent(rs.getBigDecimal("price_change_percent"));
	                t.setWeightedAvgPrice(rs.getBigDecimal("weighted_avg_price"));
	                t.setOpenPrice(rs.getBigDecimal("open_price"));
	                t.setHighPrice(rs.getBigDecimal("high_price"));
	                t.setLowPrice(rs.getBigDecimal("low_price"));
	                t.setLastPrice(rs.getBigDecimal("last_price"));
	                t.setVolume(rs.getBigDecimal("volume"));
	                t.setQuoteVolume(rs.getBigDecimal("quote_volume"));
	                t.setOpenTime(rs.getLong("open_time"));
	                t.setCloseTime(rs.getLong("close_time"));
	                t.setFirstId(rs.getInt("first_id"));
	                t.setLastId(rs.getInt("last_id"));
	                t.setTradeCount(rs.getInt("trade_count"));

	                // Загружаем индикаторы, если они есть
	                BigDecimal sma20 = rs.getBigDecimal("sma_20");
	                if (sma20 != null) {
	                    IndicatorEntry indicators = new IndicatorEntry(
	                        t.getSymbol(),
	                        "1m", // или можно взять из rs.getString("timeframe") если добавлено
	                        t.getCloseTime(),
	                        sma20,
	                        rs.getBigDecimal("sma_50"),
	                        rs.getBigDecimal("rsi_14"),
	                        rs.getBigDecimal("macd"),
	                        rs.getBigDecimal("macd_signal"),
	                        rs.getBigDecimal("bb_upper"),
	                        rs.getBigDecimal("bb_middle"),
	                        rs.getBigDecimal("bb_lower"),
	                        rs.getBigDecimal("atr_14"),
	                        rs.getBigDecimal("diff_percent")
	                    );
	                    t.setIndicatorEntry(indicators);
	                }

	                tickers.add(t);
	            }

	            return tickers;
	        }
	    });
	}


}
