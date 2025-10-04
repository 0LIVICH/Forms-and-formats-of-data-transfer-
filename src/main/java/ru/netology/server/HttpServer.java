package ru.netology.server;

import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP сервер с поддержкой обработки query параметров и параметров из тела запроса
 */
public class HttpServer {
    private static final String CRLF = "\r\n";
    private final Map<String, Handler> handlers = new ConcurrentHashMap<>();

    /**
     * Добавляет обработчик для указанного пути
     * @param path путь без query параметров (например "/messages")
     * @param handler функция обработки
     */
    public void addHandler(String path, Handler handler) {
        handlers.put(path, handler);
    }

    /**
     * Запускает сервер на указанном порту
     */
    public void listen(int port) {
        System.out.println("HTTP Server starting on port " + port);
        try (java.net.ServerSocket serverSocket = new java.net.ServerSocket(port)) {
            System.out.println("Server started successfully!");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                
                // Обрабатываем запрос в отдельном потоке
                new Thread(() -> handleRequest(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    /**
     * Обрабатывает входящий запрос
     */
    private void handleRequest(Socket clientSocket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             BufferedOutputStream out = new BufferedOutputStream(clientSocket.getOutputStream())) {
            
            Request request = parseRequest(reader);
            
            if (request == null) {
                sendError(out, "Bad Request", 400);
                return;
            }
            
            // Находим обработчик по пути (без query параметров)
            Handler handler = findHandler(request.getPath());
            
            String response;
            if (handler != null) {
                response = handler.handle(request);
            } else {
                response = createNotFoundResponse();
            }
            
            // Отправляем ответ
            out.write(response.getBytes());
            out.flush();
            
        } catch (IOException e) {
            System.err.println("Error handling request: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
    }

    /**
     * Парсит HTTP запрос
     */
    private Request parseRequest(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return null;
        }
        
        // Парсим первую строку: METHOD /path HTTP/1.1
        String[] requestParts = line.split(" ", 3);
        if (requestParts.length < 3) {
            return null;
        }
        
        String method = requestParts[0];
        String path = requestParts[1];
        
        // Читаем заголовки
        Map<String, String> headers = new HashMap<>();
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            String[] headerParts = line.split(": ", 2);
            if (headerParts.length == 2) {
                headers.put(headerParts[0].trim(), headerParts[1].trim());
            }
        }
        
        // Читаем тело запроса если есть
        String body = "";
        String contentLengthStr = headers.get("Content-Length");
        if (contentLengthStr != null) {
            try {
                int contentLength = Integer.parseInt(contentLengthStr);
                if (contentLength > 0) {
                    char[] bodyChars = new char[contentLength];
                    reader.read(bodyChars, 0, contentLength);
                    body = new String(bodyChars);
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid Content-Length: " + contentLengthStr);
            }
        }
        
        return new Request(method, path, headers, body);
    }

    /**
     * Находит обработчик для указанного пути
     */
    private Handler findHandler(String path) {
        // Нормализуем путь, убирая trailing slash
        String normalizedPath = path.endsWith("/") && path.length() > 1 ? 
                               path.substring(0, path.length() - 1) : path;
        
        return handlers.get(normalizedPath);
    }

    /**
     * Создает HTTP ответ
     */
    private String createResponse(String body, int statusCode, String statusText) {
        String statusLine = "HTTP/1.1 " + statusCode + " " + statusText + CRLF;
        String contentType = "Content-Type: text/html; charset=utf-8" + CRLF;
        String contentLength = "Content-Length: " + body.getBytes().length + CRLF;
        String connection = "Connection: close" + CRLF;
        
        return statusLine + contentType + contentLength + connection + CRLF + body;
    }

    /**
     * Создает JSON ответ
     */
    private String createJsonResponse(String jsonBody, int statusCode, String statusText) {
        String statusLine = "HTTP/1.1 " + statusCode + " " + statusText + CRLF;
        String contentType = "Content-Type: application/json; charset=utf-8" + CRLF;
        String contentLength = "Content-Length: " + jsonBody.getBytes().length + CRLF;
        String connection = "Connection: close" + CRLF;
        
        return statusLine + contentType + contentLength + connection + CRLF + jsonBody;
    }

    /**
     * Создает ответ "Not Found"
     */
    private String createNotFoundResponse() {
        String body = "<html><body><h1>404 Not Found</h1><p>The requested resource was not found.</p></body></html>";
        return createResponse(body, 404, "Not Found");
    }

    /**
     * Отправляет ошибку клиенту
     */
    private void sendError(BufferedOutputStream out, String message, int statusCode) throws IOException {
        String body = "<html><body><h1>" + statusCode + "</h1><p>" + message + "</p></body></html>";
        String response = createResponse(body, statusCode, message);
        out.write(response.getBytes());
        out.flush();
    }

    /**
     * Вспомогательный метод для создания JSON ответа (доступен извне)
     */
    public String createJsonResponse(String jsonBody) {
        return createJsonResponse(jsonBody, 200, "OK");
    }

    /**
     * Вспомогательный метод для создания HTML ответа (доступен извне)
     */
    public String createHtmlResponse(String htmlBody) {
        return createResponse(htmlBody, 200, "OK");
    }
}
