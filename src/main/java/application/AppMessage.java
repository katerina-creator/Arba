package main.java.application;

//Перечисление всех сообщений приложения
public enum AppMessage {
	//Общие ошибки и сообщения
	MSG_START_LOG(100, "Запись в лог: "),
	MSG_CHOISE_SERVER(100," ✅ Выбран сервер "),
	ERROR(100,"\n ❌ Неизвестная ошибка "),
	ERROR_FILE(100,"\n ❌ Ошибка ввода-вывода: "),
	ERROR_NODATA(100,"\n ⚠️ Список валют пуст"),
	ERROR_TABLE(100,"\n ⚠️ Ошибка обновления таблицы"),
	ERROR_DATA_LOAD_ASYNC(100,"\n ⚠️ Ошибка асинхронной загрузки данных"),
	
	
	//Ошибки и сообщения работы с БД
	MSG_DB_CONNECT_SUCCESS(100," ✅ Соединение с БД успешно установлено "),
	MSG_DB_DISCONNECT_SUCCESS(100," ✅ БД успешно закрыта "),
	
	MSG_DB_SELECT_SYMBOLINFO_SUCCESS(100," ✅ Данные о символах загружены "),
	MSG_DB_UPDATE_SYMBOLINFO_SUCCESS(100," ✅ Данные о символах обновлены "),
	MSG_DB_UPDATE_EXCHANGEINFO(100," ✅ Обновляем информацию ExchangeInfo в БД ... "),
	MSG_DB_COUNT_UPDATE(100," ✅ Обновлено записей: "),
	MSG_DB_CREATE_SYMBOLINFO(100," ✅ Структура БД SymbolInfo создана заново "),
	MSG_DB_SELECT_SYMBOLINFO_CHECKED(100,"✅ Загрузка выбранных символов"),
	MSG_DB_INSERT_KLINES_ARCHIVE(100, "✅ В архив перенесено: "),
	MSG_DB_LOAD_KLINES(100, "✅  Загружено свежих свечей " ),
	MSG_DB_LOAD_KLINES_ARCHIVE(100, "✅  Загружено свечей в архив "),
	MSG_DB_COUNT_SYMBOLS_FOR_UPDATED_HISTORY(100, "✅ Количество символов для обновлении истории - "),
	MSG_DB_COUNT_SYMBOLS_UPDATED_HISTORY(100, "✅ Обновлено истории (количество символов) - "),
	
	
	ERROR_DB_CONNECT(100, "\n ❌ Ошибка подключения к БД: "),
	ERROR_DB_DRIVER(100, "\n ❌ MySQL JDBC Driver не найден: "),
	ERROR_DB_TABLE_NOT_EXIST(100, "\n ❌ Таблица еще не создана "),
	ERROR_DB_SQL(100, "\n ❌ Ошибка при работе с sql-файлом: "),
	ERROR_DB_DOWNLOAD(100, "\n ❌ Ошибка получения данных из БД: "),
	ERROR_DB_COMMIT(100, "\n ❌ Ошибка при фиксации транзакции: "),
	ERROR_DB_ROLLBACK(100, "\n ❌ Ошибка при откате транзакции: "),
	
	ERROR_DB_SELECT_SYMBOLINFO(100, "\n ❌ Ошибка получения списка symbolinfo \n"),
	ERROR_DB_SELECT_SYMBOLINFO_FOR_TRADE(100, "\n ❌ Ошибка получения данных из symbolinfo "),
	ERROR_DB_SELECT_SYMBOLINFO_FOR_HISTORY_UPDATE(100, "⚠️ Нет символов для обновления истории"),	
	
	ERROR_DB_SELECT_MARKET_SUMMARY(100, "\n ❌ Ошибка при загрузке market_summary "),
	ERROR_DB_UPDATE_MARKET_SUMMARY(100, "\n ❌ Ошибка при обновлении таблицы market_summary "),
	
	ERROR_DB_GET_HISTORY(100, "\n ❌ Ошибка в maintainKlinesHistory "),
	ERROR_DB_SELECT_LAST_KLINES(100, "\n ❌ Ошибка получения последней истории "),
	ERROR_DB_SELECT_LAST_KLINES_ARCHIVE(100, "❌ Ошибка получения последней истории из архива "),
	ERROR_DB_UPDATE_KLINES(100, "\n ❌ Ошибка при обновлении свечей для "),
	ERROR_DB_INSERT_KLINES(100, "\n ❌ Ошибка при вставке данных свечей: "),
	ERROR_DB_INSERT_KLINES_ARCHIVE(100, "❌ Ошибка при вставке данных свечей в архив "),
	ERROR_DB_INSERT_KLINES_ARCHIVE_AND_DELETE_KLINES(100, "❌ Ошибка при вставке данных свечей в архив и удалении из klines "),
	ERROR_DB_SCRIPT_KLINES_ARCHIVE(100, "❌ Ошибка вставки и удаления не актуальной истории в klines "),
	ERROR_DB_NOT_ENOUGH_KLINES(100, "⚠️ Недостаточно свечей для  "),

	
	ERROR_DB_SELECT_TICKERS(100, "\n ❌ Ошибка получения тикеров "),
	ERROR_DB_INSERT_TICKERS(100, "\n ❌ Ошибка добавление тикера "),
	ERROR_DB_UPDATE_TICKERS(100, "\n ❌ Ошибка обновления тикера "),
	
	ERROR_DB_CALCULATED_INDICATORS(100, "\n ❌ Ошибка при расчёте индикаторов для "),
	ERROR_DB_NOT_CALCULATED_INDICATORS(100, "\n ⚠️ Индикаторы не были рассчитаны для "),
	ERROR_DB_INSERT_INDICATORS(100, "\n ❌ Ошибка добавление индикатора "),
	
	
	//Ошибки и сообщения работы с API-сервером
	MSG_SERVER_TRY_CONNECT(100, "\nУстанавливаем соединение с "),
	MSG_SERVER_TIME_CONNECT(100, "Время подключения к "),
	MSG_SERVER_CONNECT_SUCCESS(100, " ✅ Установлено соединение с "),
	MSG_SERVER_CONNECT_REPEAT(100, " ✅ Интернет восстановлен. Повторная отправка задачи..."),
	MSG_SERVER_CONNECT_CLOSING(100, "\nСоединение закрывается "),
	MSG_SERVER_CONNECT_CLOSE(100, " ✅ Соединение закрыто "),	
	
	MSG_SERVER_EXCHANGEINFO_SUCCESS(100, " ✅ Данные ExchangeInfo успешно получены "),
	MSG_SERVER_UPDATE_TIKERS(100, "\nОбновляем данные тикеров... "),
	MSG_SERVER_UPDATE_KLINES(100, "\nОбновляем данные свечей... "),
	
	MSG_SERVER_KLINES_FETCH_SUCCESS(100, "✅ Получено %d свечей для %s"),
	
	ERROR_SERVER(100, "\n ❌ Ошибка сервера: "),
	ERROR_SERVER_WAITING(100, "\n ❌Ожидание подключения к WebSocket было прервано "),
	ERROR_SERVER_FILE(100, "\n ⚠️ Файл подписи не найден: "),
	ERROR_SERVER_SEQURITY(100, "\n ❌ Ошибка безопасности: "),
	ERROR_SERVER_TIMEOUT(100, "\n ❌ Ошибка сервера: время ожидания истекло: "),
	ERROR_SERVER_SOCKET(100, "\n ❌ Ошибка сервера. Сокет не создан: "),
	ERROR_SERVER_RESET(100, "\n ❌ Соединение разорвано. Повторите попытку. "),	
	ERROR_SERVER_IO(100, "\n ❌ Ошибка передачи данных: "),		
	ERROR_SERVER_NOT_CONNECT(100, "\n ⚠️ Нет подключения к серверу " ),	
	
	ERROR_SERVER_REQUEST_ID(100, "\n ❌ Ошибка несовпадения ID запроса "),
	ERROR_SERVER_REQUEST(100, "\n ❌ Ошибка запроса: "),
	ERROR_SERVER_REQUEST_METHOD(100, "\n ❌ Метод не поддерживается API: " ),
	ERROR_SERVER_REQUEST_NODATA(100, "\n ⚠️ Нет данных для отображения"),
	
	ERROR_SERVER_REQUEST_TICKET(100, "\n ❌ Ошибка запроса тикера: "),
	ERROR_SERVER_REQUEST_KLINES_FETCH(100, "\n ❌ Ошибка запроса истории: "),	
	
	ERROR_PARSING_TICKER(100, "\n ❌ Ошибка парсинга тикера: "),
	ERROR_PARSING_TICKERARR(100, "❌ Ошибка обработки массива тикеров: "),
	
	MSG_TASK_SCHEDULED(100, " ⏳ Плановая задача запущена: "),
	MSG_TASK_COMPLETED(100, " ✅ Задача успешно завершена: "),
	ERROR_TASK_EXECUTION(100, "\n ❌ Ошибка при выполнении фоновой задачи: ")
	;

    private final String message;
	private int code;

    // Конструктор для инициализации полей
    AppMessage( int code, String message) {
        this.message = message;
        this.code = code;
    }
 

    // Метод для получения сообщения
    public String getMessage() {
        return message;
    }

    // Переопределение toString() для удобного вывода
    public String toString() {
        return message;
    }


	public int getCode() {
		return code;
	}


	public void setCode(int code) {
		this.code = code;
	}
}
