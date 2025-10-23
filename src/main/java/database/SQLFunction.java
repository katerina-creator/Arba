package main.java.database;

import java.io.IOException;
import java.sql.SQLException;

@FunctionalInterface
public interface SQLFunction<T, R> {
    R apply(T t) throws SQLException, IOException;
}
