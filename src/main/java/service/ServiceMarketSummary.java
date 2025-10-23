package main.java.service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import main.java.database.DatabaseManager;
import main.java.database.service.DatabaseService;
import main.java.database.service.DatabaseServiceMarketSummary;
import main.java.models.MarketSummaryRow;


public class ServiceMarketSummary implements AbstractService<MarketSummaryRow>{
    private DatabaseServiceMarketSummary dbServiceMarketSummary;
    
	public DatabaseServiceMarketSummary getDatabaseService() {return dbServiceMarketSummary;}

    public ServiceMarketSummary(DatabaseManager dbManager) {
		this.dbServiceMarketSummary = new DatabaseServiceMarketSummary(dbManager);
    }

	@Override
	public List<MarketSummaryRow> getAll() throws SQLException, IOException {
		return dbServiceMarketSummary.getAll();
	}

	@Override
	public long update(List<MarketSummaryRow> data) throws SQLException, IOException {
		return dbServiceMarketSummary.update(data);
	}
   

}
