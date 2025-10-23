package main.java.models;

public enum Currency {
	 	BITCOIN("BTC"),
	    ETHEREUM("ETH"),
	    RIPPLE("XRP"),
	    LITECOIN("LTC"),
	    BITCOIN_CASH("BCH"),
	    CARDANO("ADA"),
	    POLKADOT("DOT"),
	    CHAINLINK("LINK"),
	    STELLAR("XLM"),
	    BINANCE_COIN("BNB"),
		USDT("USDT"),
	    USDC("USDC"),
	    DAI("DAI"),
	    TETHER("Tether");
	
	    private final String symbol;

	    Currency(String symbol) {
	        this.symbol = symbol;
	    }

	    public String getSymbol() {
	        return symbol;
	    }
}
