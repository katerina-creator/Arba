package main.java.database.service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface DatabaseService<T> {
    List<T> getAll() throws SQLException, IOException;

    long update(List<T> data) throws SQLException, IOException;
}
