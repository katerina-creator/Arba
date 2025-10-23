package main.java.application;

public class PrivateConfig {
	 private PrivateConfig() {
	    }	 
	 
	 	public static final String DB_USER = "DB_Username";
	 	public static final String DB_PASS = "Password";
    	
	    public static final String BASE_WS_API_URL = AppUrl.URL_API_BINANCE_MAIN.getURL();	  	    
	    public static final String TESTNET_BASE_URL = AppUrl.URL_API_BINANCE_TESTNET.getURL();

	    public static final String API_KEY = "Your-API-key";
	    public static final String SECRET_KEY = "src\\main\\resources\\config\\Private_key.txt";
	    public static final String PRIVATE_KEY_PATH = "src\\main\\resources\\config\\Private_key.txt"; 

	    public static final String TESTNET_API_KEY = "Your-test-API-key";
	    public static final String TESTNET_SECRET_KEY = "src\\main\\resources\\config\\test-prv-key.pem"; 
	    public static final String TESTNET_PRIVATE_KEY_PATH = "src\\main\\resources\\config\\test-prv-key.pem"; 

}
