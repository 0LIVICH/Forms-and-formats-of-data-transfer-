package ru.netology.server;

/**
 * Простой пример использования HTTP сервера (базовая версия)
 */
public class Main {
    public static void main(String[] args) {
        HttpServer server = new HttpServer();
        
        // Обработчик для корня
        server.addHandler("/", request -> {
            String html = """
                <html>
                <head><title>Simple HTTP Server</title></head>
                <body>
                    <h1>Добро пожаловать в простой HTTP сервер!</h1>
                    <h2>Доступные эндпоинты:</h2>
                    <ul>
                        <li><a href="/messages">/messages</a> - все сообщения</li>
                        <li><a href="/hello">/hello</a> - приветствие</li>
                        <p><strong>Ограничение:</strong> query параметры НЕ поддерживаются</p>
                        <p>Например, запрос /messages?last=10 НЕ будет работать</p>
                    </ul>
                </body>
                </html>
                """;
            return server.createHtmlResponse(html);
        });
        
        // Обработчик для сообщений 
        server.addHandler("/messages", request -> {
            String html = """
                <html>
                <head><title>Messages</title></head>
                <body>
                    <h1>Сообщения</h1>
                    <p>Все сообщения:</p>
                    <ul>
                        <li>Сообщение 1: Привет, мир!</li>
                        <li>Сообщение 2: Как дела?</li>
                        <li>Сообщение 3: Без query параметров</li>
                    </ul>
                    <p><strong>Путь запроса:</strong> %s</p>
                    <p><a href='/'>Вернуться на главную</a></p>
                </body>
                </html>
                """.formatted(request.getPath());
            
            return server.createHtmlResponse(html);
        });
        
        // Обработчик для приветствия
        server.addHandler("/hello", request -> {
            String html = """
                <html>
                <head><title>Hello</title></head>
                <body>
                    <h1>Привет!</h1>
                    <p>HTTP метод: %s</p>
                    <p>Путь: %s</p>
                    <p><a href='/'>Вернуться на главную</a></p>
                </body>
                </html>
                """.formatted(request.getMethod(), request.getPath());
            
            return server.createHtmlResponse(html);
        });
        
        // Запускаем сервер на порту 9999
        server.listen(9999);
    }
}