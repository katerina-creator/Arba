package main.java.models;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class MarketSummaryRow {
	 private final StringProperty parameter;
	    private final StringProperty value;

	    public MarketSummaryRow(String parameter, String value) {
	        this.parameter = new SimpleStringProperty(parameter);
	        this.value = new SimpleStringProperty(value);
	    }

	    public StringProperty parameterProperty() {
	        return parameter;
	    }

	    public StringProperty valueProperty() {
	        return value;
	    }

	    public String getParameter() {
	        return parameter.get();
	    }

	    public String getValue() {
	        return value.get();
	    }

	    public void setParameter(String name) {
	        this.parameter.set(name);
	    }

	    public void setValue(String value) {
	        this.value.set(value);
	    }
}
