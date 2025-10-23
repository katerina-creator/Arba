package main.java.models.handlers;

import org.json.JSONObject;

// Интерфейс для хендлеров, извлекаемых и возвращаемых заданный тип данных
public interface ApiResponseHandler<T> {
    T handleResponse(JSONObject jsonResponse);
}
