package main.java.service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import main.java.database.service.DatabaseService;

public interface AbstractService <T> {
	
    List<T> getAll() throws SQLException, IOException;

    long update(List<T> data) throws SQLException, IOException;
}
