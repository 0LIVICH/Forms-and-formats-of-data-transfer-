package ru.netology.server;

import java.util.Map;

/**
 * Пример использования HTTP сервера с поддержкой query параметров
 */
public class Main {
    public static void main(String[] args) {
        HttpServer server = new HttpServer();
        
        // Обработчик для корневого пути
        server.addHandler("/", request -> {
            String html = """
                <html>
                <head><title>HTTP Server Demo</title></head>
                <body>
                    <h1>Добро пожаловать в HTTP сервер!</h1>
                    <h2>Примеры использования:</h2>
                    <ul>
                        <li><a href="/messages">/messages</a> - получить все сообщения</li>
                        <li><a href="/messages?last=10">/messages?last=10</a> - получить последние 10 сообщений</li>
                        <li><a href="/messages?id=5&count=20">/messages?id=5&count=20</a> - пример с нескольками параметрами</li>
                        <li><a href="/hello?name=Мир">/hello?name=Мир</a> - приветствие с именем</li>
                        <li><a href="/form">/form</a> - форма для тестирования POST параметров</li>
                    </ul>
                </body>
                </html>
                """;
            return server.createHtmlResponse(html);
        });
        
        // Обработчик для сообщений с поддержкой query параметров
        server.addHandler("/messages", request -> {
            StringBuilder response = new StringBuilder();
            response.append("<html><head><title>Messages</title></head><body>");
            response.append("<h1>Сообщения</h1>");
            
            // Получаем все query параметры
            Map<String, String> queryParams = request.getQueryParams().stream()
                    .collect(java.util.stream.Collectors.toMap(
                            param -> param.getName(),
                            param -> param.getValue(),
                            (existing, replacement) -> existing));
            
            if (queryParams.isEmpty()) {
                response.append("<p>Все сообщения:</p>");
                response.append("<ul>");
                response.append("<li>Сообщение 1: Привет, мир!</li>");
                response.append("<li>Сообщение 2: Как дела?</li>");
                response.append("<li>Сообщение 3: Работаем с query параметрами!</li>");
                response.append("</ul>");
            } else {
                response.append("<p>Параметры запроса:</p><ul>");
                queryParams.forEach((name, value) -> 
                    response.append("<li>").append(name).append(": ").append(value).append("</li>"));
                response.append("</ul>");
                
                // Специальная обработка для параметра 'last'
                String lastParam = request.getQueryParam("last");
                if (lastParam != null) {
                    try {
                        int count = Integer.parseInt(lastParam);
                        response.append("<p>Последние ").append(count).append(" сообщений:</p>");
                        response.append("<ul>");
                        for (int i = 1; i <= Math.min(count, 5); i++) {
                            response.append("<li>Сообщение ").append(i).append("</li>");
                        }
                        response.append("</ul>");
                    } catch (NumberFormatException e) {
                        response.append("<p style='color: red;'>Ошибка: параметр 'last' должен быть числом</p>");
                    }
                }
                
                // Специальная обработка для параметра 'id'
                String idParam = request.getQueryParam("id");
                if (idParam != null) {
                    response.append("<p>Запрошенное сообщение с ID: ").append(idParam).append("</p>");
                }
            }
            
            response.append("<p><a href='/'>Вернуться на главную</a></p>");
            response.append("</body></html>");
            
            return server.createHtmlResponse(response.toString());
        });
        
        // Обработчик для приветствия
        server.addHandler("/hello", request -> {
            String name = request.getQueryParam("name");
            if (name == null || name.trim().isEmpty()) {
                name = "Неизвестный";
            }
            
            String html = String.format("""
                <html>
                <head><title>Приветствие</title></head>
                <body>
                    <h1>Привет, %s!</h1>
                    <p>HTTP метод: %s</p>
                    <p>Путь: %s</p>
                    <p>Полный путь с параметрами: %s</p>
                    <p><a href='/'>Вернуться на главную</a></p>
                </body>
                </html>
                """, name, request.getMethod(), request.getPath(), request.getFullPath());
            
            return server.createHtmlResponse(html);
        });
        
        // Обработчик для демонстрации POST запроса с параметрами формы
        server.addHandler("/form", request -> {
            if ("POST".equals(request.getMethod())) {
                StringBuilder response = new StringBuilder();
                response.append("<html><head><title>Результат формы</title></head><body>");
                response.append("<h1>Результат обработки формы</h1>");
                
                var postParams = request.getPostParams();
                if (!postParams.isEmpty()) {
                    response.append("<p>Параметры формы:</p><ul>");
                    postParams.forEach(param -> 
                        response.append("<li>").append(param.getName()).append(": ").append(param.getValue()).append("</li>"));
                    response.append("</ul>");
                } else {
                    response.append("<p>Нет параметров в форме</p>");
                }
                
                response.append("<p><a href='/'>Вернуться на главную</a></p>");
                response.append("</body></html>");
                
                return server.createHtmlResponse(response.toString());
            } else {
                // Показываем форму для GET запроса
                String form = """
                    <html>
                    <head><title>Тестовая форма</title></head>
                    <body>
                        <h1>Тестовая форма</h1>
                        <form method="POST" action="/form">
                            <p>
                                <label for="name">Имя:</label><br>
                                <input type="text" id="name" name="name" value="Тестовое имя">
                            </p>
                            <p>
                                <label for="email">Email:</label><br>
                                <input type="email" id="email" name="email" value="test@example.com">
                            </p>
                            <p>
                                <label for="message">Сообщение:</label><br>
                                <textarea id="message" name="message">Тестовое сообщение</textarea>
                            </p>
                            <p>
                                <input type="submit" value="Отправить">
                            </p>
                        </form>
                        <p><a href='/'>Вернуться на главную</a></p>
                    </body>
                    </html>
                    """;
                return server.createHtmlResponse(form);
            }
        });
        
        // Запускаем сервер на порту 9999
        server.listen(9999);
    }
}