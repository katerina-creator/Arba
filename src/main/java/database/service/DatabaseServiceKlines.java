package main.java.database.service;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.database.DatabaseManager;
import main.java.database.SqlFileLoader;
import main.java.models.Kline;
import main.java.models.SymbolInfo;

public class DatabaseServiceKlines implements DatabaseService<Kline>{
	private DatabaseManager dbManager;
	
    public DatabaseServiceKlines(DatabaseManager dbManager) {
		super();
		this.dbManager = dbManager;
	}
    
	@Override
	public List<Kline> getAll() throws SQLException, IOException {
		// TODO Auto-generated method stub
		return null;
	}

	// Обновление данных в таблице klines
	@Override
	public long update(List<Kline> data) throws IOException, SQLException {
	    String insertSQL = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_KLINES.getURL());

	    return dbManager.withConnection(conn -> {
	        conn.setAutoCommit(false);

	        try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
	            for (Kline kline : data) {
	                pstmt.setString(1, kline.getSymbol());
	                pstmt.setLong(2, kline.getOpenTime());
	                pstmt.setBigDecimal(3, kline.getOpenPrice());
	                pstmt.setBigDecimal(4, kline.getHighPrice());
	                pstmt.setBigDecimal(5, kline.getLowPrice());
	                pstmt.setBigDecimal(6, kline.getClosePrice());
	                pstmt.setBigDecimal(7, kline.getVolume());
	                pstmt.setLong(8, kline.getCloseTime());
	                pstmt.setBigDecimal(9, kline.getQuoteVolume());
	                pstmt.setInt(10, kline.getTradeCount());
	                pstmt.setBigDecimal(11, kline.getTakerBuyBaseVolume());
	                pstmt.setBigDecimal(12, kline.getTakerBuyQuoteVolume());
	                pstmt.addBatch();
	            }

	            int[] results = pstmt.executeBatch();
	            conn.commit();
	            return (long) results.length;
	        }
	    });
	}

    // Вставка данных в архивную таблицу
	public long updateDataToArchive(List<Kline> data) throws IOException, SQLException {
	    String insertSQL = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_KLINES_ARCHIVE.getURL());

	    return dbManager.withConnection(conn -> {
	        conn.setAutoCommit(false);

	        try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
	            for (Kline kline : data) {
	                pstmt.setString(1, kline.getSymbol());
	                pstmt.setLong(2, kline.getOpenTime());
	                pstmt.setBigDecimal(3, kline.getOpenPrice());
	                pstmt.setBigDecimal(4, kline.getHighPrice());
	                pstmt.setBigDecimal(5, kline.getLowPrice());
	                pstmt.setBigDecimal(6, kline.getClosePrice());
	                pstmt.setBigDecimal(7, kline.getVolume());
	                pstmt.setLong(8, kline.getCloseTime());
	                pstmt.setBigDecimal(9, kline.getQuoteVolume());
	                pstmt.setInt(10, kline.getTradeCount());
	                pstmt.setBigDecimal(11, kline.getTakerBuyBaseVolume());
	                pstmt.setBigDecimal(12, kline.getTakerBuyQuoteVolume());
	                pstmt.addBatch();
	            }

	            int[] results = pstmt.executeBatch();
	            conn.commit();
	            return (long) results.length;
	        }
	    });
	}

    // Получение последнего времени свечи из основной таблицы
	public Long getLastKlineTime(String symbol) throws IOException, SQLException {
	    String sql = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_LAST_KLINE.getURL());

	    return dbManager.withConnection(conn -> {
	        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
	            stmt.setString(1, symbol);
	            try (ResultSet rs = stmt.executeQuery()) {
	                return rs.next() ? rs.getLong(1) : null;
	            }
	        }
	    });
	}

    // Получение последнего времени свечи из архива
	public Long getLastKlineTimeArchive(String symbol) throws IOException, SQLException {
	    String sql = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_LAST_KLINES_ARCHIVE.getURL());

	    return dbManager.withConnection(conn -> {
	        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
	            stmt.setString(1, symbol);
	            try (ResultSet rs = stmt.executeQuery()) {
	                return rs.next() ? rs.getLong(1) : null;
	            }
	        }
	    });
	}

	public int archiveOldKlines(String symbol, long cutoffTime) throws IOException, SQLException, InterruptedException {
	    String scriptTemplate = SqlFileLoader.read(AppUrl.URL_SQL_SCRIPT_KLINES_ARCHIVE.getURL());
	    AtomicInteger totalMoved = new AtomicInteger(0);
	    int maxRetries = 3;
	    int deleted = 0;

	    do {
	        boolean success = false;

	        for (int attempt = 1; attempt <= maxRetries && !success; attempt++) {
	            int attemptFinal = attempt;

	            try {
	                int deletedRows = dbManager.withConnection(conn -> {
	                    conn.setAutoCommit(false);
	                    try (Statement stmt = conn.createStatement()) {
	                        // Подставляем параметры вручную в шаблон SQL
	                        String preparedScript = scriptTemplate
	                                .replaceFirst("\\?", "'" + symbol + "'")
	                                .replaceFirst("\\?", String.valueOf(cutoffTime));

	                        // Разбиваем скрипт на отдельные команды по `;`
	                        String[] sqlStatements = preparedScript.split(";");
	                        for (String rawSql : sqlStatements) {
	                            String sql = rawSql.trim();
	                            if (!sql.isEmpty()) {
	                                stmt.executeUpdate(sql);
	                            }
	                        }

	                        conn.commit();

	                        // Поскольку DELETE повторяет вставку — возвращаем количество удалённых
	                        int affected = stmt.getUpdateCount();
	                        totalMoved.addAndGet(affected);
	                        return affected;

	                    } catch (Exception e) {
	                        conn.rollback();
	                        throw e;
	                    } finally {
	                        conn.setAutoCommit(true);
	                    }
	                });

	                deleted = deletedRows;
	                success = true;
	                Thread.sleep(100);

	            } catch (InterruptedException e) {
	                Thread.currentThread().interrupt();
	                System.err.println("⚠️ Прерывание при архивировании " + symbol + ", попытка " + attemptFinal);
	                throw e;
	            }
	        }

	        if (!success) {
	            System.err.println("❌ Не удалось завершить архивирование после " + maxRetries + " попыток: " + symbol);
	            throw new SQLException("❌ Архивирование " + symbol + " завершилось неудачей.");
	        }

	    } while (deleted >= 1000);

	    return totalMoved.get();
	}


    public List<SymbolInfo> getSymbolsWithCompleteHistory() throws IOException, SQLException {
        String sql = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_SYMBOLINFO_UPDATED_FINISHED.getURL());

        return dbManager.withConnection(conn -> {
            List<SymbolInfo> list = new ArrayList<>();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    SymbolInfo info = new SymbolInfo();
                    info.setSymbol(rs.getString("symbol"));
                    info.setStatus(rs.getString("status"));
                    list.add(info);
                }

            }
            return list;
        });
    }

    public List<SymbolInfo> getSymbolsForHistoryForUpdate() throws IOException, SQLException {
        String sql = SqlFileLoader.read(AppUrl.URL_SQL_UPDATE_SYMBOLINFO_HYSTORY_FOR_UPDATE.getURL());

        return dbManager.withConnection(conn -> {
            List<SymbolInfo> list = new ArrayList<>();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    SymbolInfo info = new SymbolInfo();
                    info.setSymbol(rs.getString("symbol"));
                    info.setStatus(rs.getString("status"));
                    list.add(info);
                }

            }
            return list;
        });
    }

    public List<Kline> getLastKlines(String symbol, int limit) throws  IOException, SQLException {
        String sql = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_LAST_KLINES.getURL());

        return dbManager.withConnection(conn -> {
            List<Kline> klines = new ArrayList<>();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            	stmt.setString(1, symbol); // symbol → klines
            	stmt.setString(2, symbol); // symbol → klines_archive
            	stmt.setInt(3, limit);     // limit → общий LIMIT

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Kline kline = new Kline();
                        kline.setSymbol(rs.getString("symbol"));
                        kline.setOpenTime(rs.getLong("open_time"));
                        kline.setOpenPrice(rs.getBigDecimal("open_price"));
                        kline.setHighPrice(rs.getBigDecimal("high_price"));
                        kline.setLowPrice(rs.getBigDecimal("low_price"));
                        kline.setClosePrice(rs.getBigDecimal("close_price"));
                        kline.setVolume(rs.getBigDecimal("volume"));
                        kline.setCloseTime(rs.getLong("close_time"));
                        kline.setQuoteVolume(rs.getBigDecimal("quote_volume"));
                        kline.setTradeCount(rs.getInt("trade_count"));
                        // Добавь остальные поля, если они есть
                        klines.add(kline);
                    }
                }
            }
            // Обязательно отсортируем по времени возрастания
            klines.sort(Comparator.comparingLong(Kline::getCloseTime));
            return klines;
        });
    }

	public List<SymbolInfo> getSymbolsFromTicker() {
		// TODO Auto-generated method stub
		return null;
	}

}