package main.java.database;

import java.io.IOException;
import java.io.InputStream;

import main.java.application.AppMessage;

public class SqlFileLoader {
	 public static String read(String resourcePath) throws IOException {
	        try (InputStream is = SqlFileLoader.class.getClassLoader().getResourceAsStream(resourcePath)) {
	            if (is == null) {
	                throw new IOException(AppMessage.ERROR_FILE.getMessage() + resourcePath);
	            }
	            return new String(is.readAllBytes());
	        }
	    }
	 
}
