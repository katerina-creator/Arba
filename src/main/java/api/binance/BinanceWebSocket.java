package main.java.api.binance;

import main.java.controllers.EventHandlerController.TaskErrorHandler;
import main.java.controllers.EventHandlerController.TaskMessageHandler;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

//КЛАСС ПОКА НЕ ИСПОЛЬЗУЕМ, ТОЛЬКО ДЛЯ ЛАЙФ ДАННЫХ
public class BinanceWebSocket implements WebSocket  {

    private final TaskMessageHandler messageHandler;
    private final TaskErrorHandler errorHandler;
    private final BinanceWebSocketListener listener;
    private final OkHttpClient httpClient = new OkHttpClient(); // ✅ OkHttp-клиент

    private WebSocket socket;        // ✅ переменная сокета
    private boolean connected = false; // ✅ флаг состояния соединения

    public BinanceWebSocket(BinanceWebSocketListener listener, TaskMessageHandler messageHandler, TaskErrorHandler errorHandler, String endpointUrl) {
        this.messageHandler = messageHandler;
        this.errorHandler = errorHandler;
        this.listener = new BinanceWebSocketListener(messageHandler, errorHandler);
        connect(endpointUrl);
    }
    
    public BinanceWebSocketListener getListener() {
        return this.listener;
    }
    


    private void connect(String endpointUrl) {
        Request request = new Request.Builder()
            .url(endpointUrl)
            .build();

        socket = httpClient.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                connected = true;
                messageHandler.onMessage("🔓 WebSocket открыт");
                messageHandler.onMessage("✅ WebSocket соединение установлено");
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                try {
                    // Пробрасываем входящее сообщение в существующий listener
                    listener.onText(text);
                } catch (Exception e) {
                    errorHandler.onError(new RuntimeException("❌ Ошибка обработки сообщения WebSocket: " + e.getMessage(), e));
                }
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                connected = false;
                errorHandler.onError(new RuntimeException("❌ Ошибка WebSocket: " + t.getMessage(), t));
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                connected = false;
                messageHandler.onMessage("⚠️ WebSocket закрывается: " + reason);
                webSocket.close(code, reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                connected = false;
                messageHandler.onMessage("❌ WebSocket закрыт: " + reason);
            }
        });
    }
    
    public boolean isConnected() {
        return connected;
    }

    public WebSocket getSocket() {
        return socket;
    }

	@Override
	public void cancel() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public boolean close(int arg0, String arg1) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public long queueSize() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public Request request() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean send(String arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean send(ByteString arg0) {
		// TODO Auto-generated method stub
		return false;
	}

}
