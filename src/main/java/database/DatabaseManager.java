package main.java.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import main.java.application.AppMessage;
import main.java.application.AppUrl;

import java.io.IOException;
import java.sql.*;
import java.util.function.Consumer;
import java.util.function.Function;

public class DatabaseManager {

    private HikariDataSource dataSource;
    private String dbName;

    // Пути к SQL-запросам
    private String sqlSelectSymbolInfo = AppUrl.URL_SQL_SELECT_SYMBOLINFO.getURL();
    private String sqlSelectSymbolInfoTrading = AppUrl.URL_SQL_SELECT_SYMBOLINFO_NOTRASH.getURL();
    private String sqlSelectSymbolInfoFilter = AppUrl.URL_SQL_SELECT_SYMBOLINFO_FILTER.getURL();
    private String sqlCreateSymbolInfo = AppUrl.URL_SQL_CREATE_SYMBOLINFO_ALL.getURL();
    private String sqlInsertSymbolInfo = AppUrl.URL_SQL_INSERT_SYMBOLINFO.getURL();
    private String sqlInsertSymbolInfoOrderType = AppUrl.URL_SQL_INSERT_SYMBOLINFO_ORDERTYPE.getURL();
    private String sqlInsertSymbolInfoFilter = AppUrl.URL_SQL_INSERT_SYMBOLINFO_FILTER.getURL();
    private String sqlInsertSymbolInfoPermissions = AppUrl.URL_SQL_INSERT_SYMBOLINFO_PERMISSIONS.getURL();
    private String sqlInsertSymbolInfoPermissionSet = AppUrl.URL_SQL_INSERT_SYMBOLINFO_PERMISSION_SET.getURL();
    private String sqlInsertSymbolInfoPreventionMode = AppUrl.URL_SQL_INSERT_SYMBOLINFO_PREVENTION_MODES.getURL();
    private String sqlSelectCountKlines = AppUrl.URL_SQL_SELECT_COUNT_KLINES.getURL();
    private String sqlInsertKlines = AppUrl.URL_SQL_INSERT_KLINES.getURL();

    public DatabaseManager(String dbName, String user, String password) {
        setDbName(dbName);

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbName);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(30);
        config.setIdleTimeout(300000);
        config.setConnectionTimeout(30000);
        config.setTransactionIsolation("TRANSACTION_READ_COMMITTED");

        this.dataSource = new HikariDataSource(config);
    }
    
    public void wrap(RunnableWithSQLOrIO runnable, String methodName) throws SQLException, IOException {
        try {
            runnable.run();
        } catch (SQLException e) {
            throw new SQLException(AppMessage.ERROR_DB_SQL.getMessage()+ methodName + ": ", e);
        } catch (IOException e) {
            throw new IOException(AppMessage.ERROR_FILE.getMessage() + methodName + ": ", e);
        }
    }

    
    public <T> T withConnection(SQLFunction<Connection, T> function) throws SQLException, IOException {
        try (Connection conn = getConnection()) {
            return function.apply(conn);
        }
    }
    
    public void withConnectionVoid(SQLConsumer<Connection> consumer) throws SQLException, IOException {
        try (Connection conn = getConnection()) {
            consumer.accept(conn); // пробрасывает SQLException
        }
    }

    public PreparedStatement prepareStatement(String sql) throws SQLException {
        return getConnection().prepareStatement(sql);
    }

    public ResultSet executeQuerySelect(String sql) throws SQLException {
        Statement stmt = getConnection().createStatement();
        return stmt.executeQuery(sql);
    }

    public ResultSet executeQuerySelect(String sql, String param) throws SQLException {
        PreparedStatement pstmt = getConnection().prepareStatement(sql);
        pstmt.setString(1, param);
        return pstmt.executeQuery();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public String getDbName() {
        return dbName;
    }

    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

    public String getSqlCreateSymbolInfo() {
        return sqlCreateSymbolInfo;
    }

    public void setSqlCreateSymbolInfo(String sqlCreateSymbolInfo) {
        this.sqlCreateSymbolInfo = sqlCreateSymbolInfo;
    }

    public String getSqlInsertSymbolInfo() {
        return sqlInsertSymbolInfo;
    }

    public void setSqlInsertSymbolInfo(String sqlInsertSymbolInfo) {
        this.sqlInsertSymbolInfo = sqlInsertSymbolInfo;
    }

    public String getSqlInsertSymbolInfoOrderType() {
        return sqlInsertSymbolInfoOrderType;
    }

    public void setSqlInsertSymbolInfoOrderType(String sqlInsertSymbolInfoOrderType) {
        this.sqlInsertSymbolInfoOrderType = sqlInsertSymbolInfoOrderType;
    }

    public String getSqlInsertSymbolInfoFilter() {
        return sqlInsertSymbolInfoFilter;
    }

    public void setSqlInsertSymbolInfoFilter(String sqlInsertSymbolInfoFilter) {
        this.sqlInsertSymbolInfoFilter = sqlInsertSymbolInfoFilter;
    }

    public String getSqlInsertSymbolInfoPermissions() {
        return sqlInsertSymbolInfoPermissions;
    }

    public void setSqlInsertSymbolInfoPermissions(String sqlInsertSymbolInfoPermissions) {
        this.sqlInsertSymbolInfoPermissions = sqlInsertSymbolInfoPermissions;
    }

    public String getSqlInsertSymbolInfoPermissionSet() {
        return sqlInsertSymbolInfoPermissionSet;
    }

    public void setSqlInsertSymbolInfoPermissionSet(String sqlInsertSymbolInfoPermissionSet) {
        this.sqlInsertSymbolInfoPermissionSet = sqlInsertSymbolInfoPermissionSet;
    }

    public String getSqlInsertSymbolInfoPreventionMode() {
        return sqlInsertSymbolInfoPreventionMode;
    }

    public void setSqlInsertSymbolInfoPreventionMode(String sqlInsertSymbolInfoPreventionMode) {
        this.sqlInsertSymbolInfoPreventionMode = sqlInsertSymbolInfoPreventionMode;
    }

    public String getSqlSelectSymbolInfo() {
        return sqlSelectSymbolInfo;
    }

    public void setSqlSelectSymbolInfo(String sqlSelectSymbolInfo) {
        this.sqlSelectSymbolInfo = sqlSelectSymbolInfo;
    }

    public String getSqlSelectSymbolInfoFilter() {
        return sqlSelectSymbolInfoFilter;
    }

    public void setSqlSelectSymbolInfoFilter(String sqlSelectSymbolInfoFilter) {
        this.sqlSelectSymbolInfoFilter = sqlSelectSymbolInfoFilter;
    }

    public String getSqlSelectSymbolInfoTrading() {
        return sqlSelectSymbolInfoTrading;
    }

    public String getSqlInsertKlines() {
        return sqlInsertKlines;
    }

    public void setSqlInsertKlines(String sqlInsertKlines) {
        this.sqlInsertKlines = sqlInsertKlines;
    }

    public String getSqlSelectCountKlines() {
        return sqlSelectCountKlines;
    }

    public void setSqlSelectCountKlines(String sqlSelectCountKlines) {
        this.sqlSelectCountKlines = sqlSelectCountKlines;
    }
}
