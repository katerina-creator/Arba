package main.java.database;

import java.io.IOException;
import java.sql.SQLException;

@FunctionalInterface
public interface RunnableWithSQLOrIO {
    void run() throws SQLException, IOException;
}