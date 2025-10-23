package main.java.database.service;

import java.io.IOException;
import java.sql.*;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.application.AppMessage;
import main.java.application.AppUrl;
import main.java.database.DatabaseManager;
import main.java.database.SQLFunction;
import main.java.database.SqlFileLoader;
import main.java.models.SymbolInfo;
import main.java.models.SymbolInfo.Filter;

public class DatabaseServiceSymbolInfo implements  DatabaseService<SymbolInfo>{
	private DatabaseManager dbManager;

    public DatabaseServiceSymbolInfo(DatabaseManager dbManager) {
		super();
		this.dbManager = dbManager;
	}

    public void createStructureSymbolInfo() throws SQLException, IOException  {
        String sql = AppUrl.URL_SQL_CREATE_SYMBOLINFO_ALL.getURL();

        dbManager.withConnectionVoid(conn -> {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
            }
        });
    }

    
    @Override
    public List<SymbolInfo> getAll() throws SQLException, IOException {
        String sqlSymbolInfo = SqlFileLoader.read(AppUrl.URL_SQL_SELECT_SYMBOLINFO_NOTRASH.getURL());

        return dbManager.withConnection(conn -> {
            ObservableList<SymbolInfo> databaseData = FXCollections.observableArrayList();

            try (PreparedStatement stmtSymbols = conn.prepareStatement(sqlSymbolInfo);
                 ResultSet rsSymbolInfo = stmtSymbols.executeQuery()) {

                while (rsSymbolInfo.next()) {
                    SymbolInfo symbol = new SymbolInfo();
                    symbol.setSymbol(rsSymbolInfo.getString("symbol"));
                    symbol.setStatus(rsSymbolInfo.getString("status"));
                    databaseData.add(symbol);
                }
            }

            return databaseData;
        });
    }


    @Override
    public long update(List<SymbolInfo> data) throws SQLException, IOException {
        String insertSymbolInfoSQL = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_SYMBOLINFO.getURL());

        // Явно указываем тип лямбды как SQLFunction
        return dbManager.withConnection((SQLFunction<Connection, Long>) conn -> {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(insertSymbolInfoSQL, PreparedStatement.RETURN_GENERATED_KEYS)) {
                for (SymbolInfo symbol : data) {
                    pstmt.setString(1, symbol.getSymbol());
                    pstmt.setString(2, symbol.getStatus());
                    pstmt.setString(3, symbol.getBaseAsset());
                    pstmt.setInt(4, symbol.getBaseAssetPrecision());
                    pstmt.setString(5, symbol.getQuoteAsset());
                    pstmt.setInt(6, symbol.getQuoteAssetPrecision());
                    pstmt.setBoolean(7, symbol.getIcebergAllowed());
                    pstmt.setBoolean(8, symbol.getOcoAllowed());
                    pstmt.setBoolean(9, symbol.getIsSpotTradingAllowed());
                    pstmt.setBoolean(10, symbol.getIsMarginTradingAllowed());
                    pstmt.setString(11, symbol.getDefaultSelfTradePreventionMode());
                    pstmt.executeUpdate();

                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            long generatedId = rs.getLong(1);

                            dbManager.wrap(() -> insertOrderType(conn, generatedId, symbol.getOrderTypes()), "insertOrderType");
                            dbManager.wrap(() -> insertFilter(conn, generatedId, symbol.getFilters()), "insertFilter");
                            dbManager.wrap(() -> insertPermission(conn, generatedId, symbol.getPermissions()), "insertPermission");
                            dbManager.wrap(() -> insertPermissionSet(conn, generatedId, symbol.getPermissionSets()), "insertPermissionSet");
                            dbManager.wrap(() -> insertPreventionMode(conn, generatedId, symbol.getAllowedSelfTradePreventionModes()), "insertPreventionMode");
                        }
                    }
                }
            }

            conn.commit();
            return (long) data.size();
        });
    }

    private void insertOrderType(Connection conn, long symbolId, List<String> orderType) throws SQLException, IOException {
        String insertOrderTypeSQL = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_SYMBOLINFO_ORDERTYPE.getURL());
        try (PreparedStatement pstmt = conn.prepareStatement(insertOrderTypeSQL)) {
            for (String type : orderType) {
                pstmt.setLong(1, symbolId);
                pstmt.setString(2, type);
                pstmt.executeUpdate();
            }
        }
    }

    private void insertFilter(Connection conn, long symbolId, List<Filter> filters) throws SQLException, IOException {
        String insertFilterSQL = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_SYMBOLINFO_FILTER.getURL());
        try (PreparedStatement pstmt = conn.prepareStatement(insertFilterSQL)) {
            for (Filter filter : filters) {
                pstmt.setLong(1, symbolId);
                pstmt.setString(2, filter.getFilterType());
                pstmt.setObject(3, filter.getMinPrice());
                pstmt.setObject(4, filter.getMaxPrice());
                pstmt.setObject(5, filter.getTickSize());
                pstmt.setObject(6, filter.getMinQty());

                if (filter.getMaxQty() != null) {
                    pstmt.setObject(7, filter.getMaxQty());
                } else {
                    pstmt.setNull(7, Types.DECIMAL);
                }

                pstmt.setObject(8, filter.getStepSize());
                pstmt.setObject(9, filter.getMinNotional());
                pstmt.executeUpdate();
            }
        }
    }

    private void insertPermission(Connection conn, long symbolId, List<String> permissions) throws SQLException, IOException {
        String insertPermissionSQL = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_SYMBOLINFO_PERMISSIONS.getURL());
        try (PreparedStatement pstmt = conn.prepareStatement(insertPermissionSQL)) {
            for (String permission : permissions) {
                pstmt.setLong(1, symbolId);
                pstmt.setString(2, permission);
                pstmt.executeUpdate();
            }
        }
    }

    private void insertPermissionSet(Connection conn, long symbolId, List<List<String>> list) throws SQLException, IOException {
        String insertPermissionSetSQL = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_SYMBOLINFO_PERMISSION_SET.getURL());
        try (PreparedStatement pstmt = conn.prepareStatement(insertPermissionSetSQL)) {
            for (List<String> permissionSetList : list) {
                for (String permissionSet : permissionSetList) {
                    pstmt.setLong(1, symbolId);
                    pstmt.setString(2, permissionSet);
                    pstmt.executeUpdate();
                }
            }
        }
    }

    private void insertPreventionMode(Connection conn, long symbolId, List<String> preventionModes) throws SQLException, IOException {
        String insertPreventionModeSQL = SqlFileLoader.read(AppUrl.URL_SQL_INSERT_SYMBOLINFO_PREVENTION_MODES.getURL());
        try (PreparedStatement pstmt = conn.prepareStatement(insertPreventionModeSQL)) {
            for (String mode : preventionModes) {
                pstmt.setLong(1, symbolId);
                pstmt.setString(2, mode);
                pstmt.executeUpdate();
            }
        }
    }

}
