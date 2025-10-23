package main.java.database.service;

import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.database.DatabaseManager;
import main.java.database.SqlFileLoader;
import main.java.models.MarketSummary;
import main.java.models.MarketSummaryRow;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class DatabaseServiceMarketSummary  implements DatabaseService<MarketSummaryRow>{
	private DatabaseManager dbManager;

    public DatabaseServiceMarketSummary(DatabaseManager dbManager) {
		super();
		this.dbManager = dbManager;
	}
    
	@Override
	public List<MarketSummaryRow> getAll() throws SQLException, IOException {
		  String sql = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_MARKET_SUMMARY.getURL());

		    return dbManager.withConnection(conn -> {
		        List<MarketSummaryRow> rows = new ArrayList<>();

		        try (PreparedStatement stmt = conn.prepareStatement(sql);
		             ResultSet rs = stmt.executeQuery()) {

		            while (rs.next()) {
		                String param = rs.getString(1);
		                String value = rs.getString(2);
		                rows.add(new MarketSummaryRow(param, value));
		            }
		        }

		        return rows;
		    });
	}

	// Запуск обновления market_summary
	@Override
	public long update(List<MarketSummaryRow> data) throws SQLException, IOException {
	    String updateSQL = SqlFileLoader.read(AppUrl.URL_SQL_UPDATE_MARKET_SUMMARY.getURL());

	    return dbManager.withConnection(conn -> {
	        try (PreparedStatement stmt = conn.prepareStatement(updateSQL)) {
	            return (long) stmt.executeUpdate(); // возвращает количество затронутых строк
	        } catch (SQLException e) {
	            throw new RuntimeException(AppMessage.ERROR_DB_UPDATE_MARKET_SUMMARY.getMessage() + e.getMessage(), e);
	        }
	    });
	}


    // Загрузка данных market_summary
    public Optional<MarketSummary> loadSummary() throws SQLException, IOException {
        String selectSQL = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_MARKET_SUMMARY.getURL());

        return dbManager.withConnection(conn -> {
            try (PreparedStatement stmt = conn.prepareStatement(selectSQL);
                 ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    MarketSummary summary = new MarketSummary();
                    summary.setTotalSymbols(rs.getInt("total_symbols"));
                    summary.setLiquidSymbols(rs.getInt("liquid_symbols"));
                    summary.setUpdatedSymbols(rs.getInt("updated_symbols"));
                    summary.setFullHistorySymbols(rs.getInt("full_history_symbols"));
                    summary.setLastUpdated(rs.getTimestamp("last_updated").toLocalDateTime());
                    summary.setAvgVolume24h(rs.getBigDecimal("avg_volume_24h"));
                    summary.setTopSymbol(rs.getString("top_symbol"));
                    summary.setTopSymbolVolume(rs.getBigDecimal("top_symbol_volume"));
                    summary.setSymbolsWithoutKlines(rs.getInt("symbols_without_klines"));
                    return Optional.of(summary);
                }

            } catch (SQLException e) {
                throw new RuntimeException(AppMessage.ERROR_DB_SELECT_MARKET_SUMMARY.getMessage() + e.getMessage(), e);
            }

            return Optional.empty();
        });
    }
       
}
