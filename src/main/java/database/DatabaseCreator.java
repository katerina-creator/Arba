package main.java.database;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DatabaseCreator {
	
	//Делаем резервную копию
	private void doCopy(String dbName) {
        String dbPath = "jdbc:sqlite:" + dbName;

        try {
            // Проверяем, существует ли база данных
            File dbFile = new File(dbName);
            if (dbFile.exists()) {
                // Создаем папку History, если ее нет
                File historyDir = new File("History");
                if (!historyDir.exists()) {
                    historyDir.mkdir();
                }

                // Создаем резервное имя с отметкой времени
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                String backupFileName = "History/" + dbName.replace(".db", "_" + timestamp + ".db");

                // Копируем файл в папку History
                Files.copy(dbFile.toPath(), Paths.get(backupFileName), StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Backup создан: " + backupFileName);

                // Удаляем текущий файл базы данных, чтобы создать новый
                dbFile.delete();
                System.out.println("Старый файл базы данных удален.");
            }

            // Создаем новое подключение к базе данных
            String url = dbPath;
            // Здесь должен идти код для создания подключения и самой базы данных
            System.out.println("Создано новое подключение к базе данных: " + dbPath);

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Ошибка при создании резервной копии базы данных.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Ошибка при создании базы данных.");
        }
    }

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		 String url = "jdbc:sqlite:arba.db";  // Файл базы данных mydatabase.db будет создан в корне проекта
		 
		 String sql_createFilters = "CREATE TABLE IF NOT EXISTS Filters (\n"
		           + " id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
		           + " filterType TEXT NOT NULL,\n"
		           + " minPrice TEXT,\n"
		           + " maxPrice TEXT,\n"
		           + " tickSize TEXT,\n"
		           + " minQty TEXT,\n"
		           + " maxQty TEXT,\n"
		           + " stepSize TEXT,\n"
		           + " minNotional TEXT\n"
		           + ");";
	        
		 String sql_createSymbolInfo = "CREATE TABLE IF NOT EXISTS SymbolInfoBinance (\n"
		           + " id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
		           + " symbol TEXT NOT NULL,\n"
		           + " status TEXT NOT NULL,\n"
		           + " baseAsset TEXT NOT NULL,\n"
		           + " baseAssetPrecision INTEGER NOT NULL,\n"
		           + " quoteAsset TEXT NOT NULL,\n"
		           + " quoteAssetPrecision INTEGER NOT NULL,\n"
		           + " orderTypes TEXT NOT NULL,\n"  // Список строк в виде JSON
		           + " icebergAllowed BOOLEAN NOT NULL,\n"
		           + " ocoAllowed BOOLEAN NOT NULL,\n"
		           + " isSpotTradingAllowed BOOLEAN NOT NULL,\n"
		           + " isMarginTradingAllowed BOOLEAN NOT NULL,\n"
		           + " filters TEXT NOT NULL,\n"  // Список фильтров в виде JSON
		           + " permissions TEXT NOT NULL,\n"  // Список строк в виде JSON
		           + " permissionSets TEXT NOT NULL,\n"  // Список списков строк в виде JSON
		           + " defaultSelfTradePreventionMode TEXT NOT NULL,\n"
		           + " allowedSelfTradePreventionModes TEXT NOT NULL\n"  // Список строк в виде JSON
		           + ");";

	        try (Connection conn = DriverManager.getConnection(url);
	             Statement stmt = conn.createStatement()) {
	            // Выполнение SQL-запроса для создания таблицы
	            stmt.execute(sql_createSymbolInfo);
	            System.out.println("База данных и таблица успешно созданы.");
	        } catch (SQLException e) {
	            System.out.println("Ошибка подключения или создания базы данных: " + e.getMessage());
	        }
	}

}
