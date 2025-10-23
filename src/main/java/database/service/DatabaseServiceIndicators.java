package main.java.database.service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

import main.java.application.AppUrl;
import main.java.database.DatabaseManager;
import main.java.database.SqlFileLoader;
import main.java.models.IndicatorEntry;


public class DatabaseServiceIndicators {
		private DatabaseManager dbManager;

	    public DatabaseServiceIndicators(DatabaseManager dbManager) {
			this.dbManager = dbManager;
		}

	    public void save(IndicatorEntry entry) throws IOException, SQLException {
	        String sql = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_INDICATOR.getURL());

	        try (Connection conn = dbManager.getConnection();
	             PreparedStatement stmt = conn.prepareStatement(sql)) {

	            stmt.setString(1, entry.getSymbol());
	            stmt.setString(2, entry.getTimeframe());
	            stmt.setLong(3, entry.getCloseTime());

	            stmt.setObject(4, entry.getSma20Safe(), Types.DOUBLE);
	            stmt.setObject(5, entry.getSma50Safe(), Types.DOUBLE);
	            stmt.setObject(6, entry.getRsi14Safe(), Types.DOUBLE);
	            stmt.setObject(7, entry.getMacdSafe(), Types.DOUBLE);
	            stmt.setObject(8, entry.getMacdSignalSafe(), Types.DOUBLE);

	            stmt.setObject(9, entry.getBbUpperSafe(), Types.DOUBLE);
	            stmt.setObject(10, entry.getBbMiddleSafe(), Types.DOUBLE);
	            stmt.setObject(11, entry.getBbLowerSafe(), Types.DOUBLE);

	            stmt.setObject(12, entry.getAtr14Safe(), Types.DOUBLE);
	            stmt.setObject(13, entry.getDiffPercentSafe(), Types.DOUBLE);

	            stmt.executeUpdate();
	        }
	    }

}
