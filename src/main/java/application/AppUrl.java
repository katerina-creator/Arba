package main.java.application;

public enum AppUrl {
	URL_DATABASE(001, "jdbc:mysql://localhost:3306/arba_db?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC"),
	URL_MAINVIEW(002,"/ui/fxml/MainView.fxml"),
	URL_TABLE_MARKET_SUMMARY(003,"/ui/fxml/TableMarketSummary.fxml"), 
	URL_TABLE_TICKERS(004,"/ui/fxml/TableTickers.fxml"), 
	URL_STYLE(005, "/ui/css/application.css"),
	URL_ICON_LOGO(006, "/ui/img/logo.png"),
	
	URL_API_BINANCE_TESTNET(101, "https://testnet.binance.vision/api"),
	URL_API_BINANCE_MAIN(102, "https://api.binance.com"),
	URL_API_BINANCE_MAIN_1(103, "https://api1.binance.com"),
	URL_API_BINANCE_MAIN_2(104, "https://api2.binance.com"),
	URL_API_BINANCE_MAIN_3(105, "https://api3.binance.com"),
	URL_API_BINANCE_MAIN_4(106, "https://api4.binance.com"),
	URL_API_BINANCE_STREAM(107, "wss://stream.binance.com:9443/ws/!ticker@arr"),
	
		
	URL_PATH_IMG_TRASH(201, "img/trash.png"),
	
	URL_SQL_SELECT_SYMBOLINFO(300, "database/MySQL_query/select_symbolinfo.sql"),
	
	URL_SQL_SELECT_TICKER_FOR_UPDATE_KLINES(301, "database/MySQL_query/select_ticker_for_update.sql"),
	URL_SQL_SELECT_SYMBOLINFO_UPDATED_FINISHED(302, "database/MySQL_query/select_symbolinfo_history_updated_finished.sql"),
	URL_SQL_UPDATE_SYMBOLINFO_HYSTORY_FOR_UPDATE(304, "database/MySQL_query/select_symbolinfo_history_for_update.sql"),

	
	URL_SQL_SELECT_SYMBOLINFO_PARAMETER(310, "database/MySQL_query/select_symbolinfo_parameter.sql"),
	URL_SQL_SELECT_SYMBOLINFO_NOTRASH(311, "database/MySQL_query/select_symbolinfo_notrash.sql"),
	URL_SQL_SELECT_SYMBOLINFO_FILTER(312, "database/MySQL_query/select_symbolinfo_filter.sql"),
	URL_SQL_CREATE_SYMBOLINFO_ALL(313, "database/MySQL_query/create_symbolinfo_all.sql"),
	
	URL_SQL_INSERT_SYMBOLINFO(320, "database/MySQL_query/insert_symbolinfo.sql"),
	URL_SQL_INSERT_SYMBOLINFO_ORDERTYPE(321, "database/MySQL_query/insert_symbolinfo_ordertype.sql"),
	URL_SQL_INSERT_SYMBOLINFO_FILTER(322, "database/MySQL_query/insert_symbolinfo_filter.sql"),
	URL_SQL_INSERT_SYMBOLINFO_PERMISSIONS(323, "database/MySQL_query/insert_symbolinfo_permissions.sql"),
	URL_SQL_INSERT_SYMBOLINFO_PERMISSION_SET(324, "database/MySQL_query/insert_symbolinfo_permission_set.sql"),
	URL_SQL_INSERT_SYMBOLINFO_PREVENTION_MODES(325, "database/MySQL_query/insert_symbolinfo_prevention_modes.sql"), 
	
	
	URL_SQL_UPDATE_MARKET_SUMMARY(333, "database/MySQL_query/update_market_summary.sql"),
	URL_SQL_SELECT_MARKET_SUMMARY(334, "database/MySQL_query/select_market_summary.sql"),
	
	URL_SQL_SELECT_LAST_KLINE(335, "database/MySQL_query/select_last_kline.sql"),
	URL_SQL_SELECT_COUNT_KLINES(336, "database/MySQL_query/select_count_klines.sql"),
	URL_SQL_INSERT_KLINES(337, "database/MySQL_query/insert_klines.sql"),
	
	URL_SQL_INSERT_KLINES_ARCHIVE(338, "database/MySQL_query/insert_klines_archive.sql"), 
	URL_SQL_SCRIPT_KLINES_ARCHIVE(339, "database/MySQL_query/script_klines_archive.sql"), 
	
	
	URL_SQL_SELECT_LAST_KLINES_ARCHIVE(340, "database/MySQL_query/select_last_klines_archive.sql"), 
	URL_SQL_SELECT_LAST_KLINES(341, "database/MySQL_query/select_last_klines.sql"), 
	
	URL_SQL_SELECT_TICKERS(330, "database/MySQL_query/select_tickers.sql"),
	URL_SQL_UPDATE_TICKER(330, "database/MySQL_query/update_ticker.sql"),
	URL_SQL_INSERT_TICKER(330, "database/MySQL_query/insert_ticker.sql"),
	
	URL_SQL_INSERT_INDICATOR(330, "database/MySQL_query/insert_indicator.sql")
	;
	
	
    private int code = 0;
    private String url;
	
    AppUrl(int code, String url) {
    	 this.code = code;
         this.url = url;
	}
    
    // Метод для получения кода
    public int getCode() {
        return code;
    }

	// Метод для получения url
    public String getURL() {
        return url;
    }
}
