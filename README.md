# HTTP Сервер с поддержкой Query параметров

Этот проект реализует HTTP сервер с поддержкой обработки query параметров из URL и параметров из тела запроса (application/x-www-form-urlencoded).

## Функциональность

### Основные возможности:
- ✅ Обработка HTTP запросов (GET, POST)
- ✅ Парсинг query параметров из URL
- ✅ Обработка параметров из тела запроса (application/x-www-form-urlencoded)
- ✅ Поиск хендлеров по пути без query параметров

### Методы класса Request:
- `getQueryParam(String name)` - получение query параметра по имени
- `getQueryParams()` - получение всех query параметров
- `getPostParam(String name)` - получение параметра из POST запроса
- `getPostParams()` - получение всех POST параметров
- `getPath()` - получение пути без query параметров
- `getFullPath()` - получение полного пути с query параметрами

## Технологии

- Java 17
- Maven
- Apache HttpComponents для парсинга URL encoded параметров
- Commons FileUpload для multipart запросов

## Использование

### Запуск сервера:

```bash
mvn compile exec:java -Dexec.mainClass="ru.netology.server.Main"
```

Сервер запустится на порту 9999.

### Тестирование:

```bash
mvn compile exec:java -Dexec.mainClass="ru.netology.server.RequestTest"
```

### Примеры запросов:

1. **GET с query параметрами:**
   ```
   GET /messages?last=10&id=5 HTTP/1.1
   ```

2. **POST с формой:**
   ```
   POST /form HTTP/1.1
   Content-Type: application/x-www-form-urlencoded
   Content-Length: 23
   
   name=Иван&email=ivan@example.com
   ```

### Примеры использования в коде:

```java
// Регистрация обработчика
server.addHandler("/messages", request -> {
    // Получение query параметра
    String lastParam = request.getQueryParam("last");
    
    // Получение всех query параметров
    List<NameValuePair> params = request.getQueryParams();
    
    // Обработка запроса
    return server.createJsonResponse("{'messages': []}");
});
```

## Примеры обращения к серверу:

1. `http://localhost:9999/` - главная страница
2. `http://localhost:9999/messages` - все сообщения
3. `http://localhost:9999/messages?last=10` - последние 10 сообщений
4. `http://localhost:9999/messages?id=5&count=20` - сообщение с ID=5, ограничение 20
5. `http://localhost:9999/hello?name=Мир` - приветствие с именем
6. `http://localhost:9999/form` - тестовая форма

## Архитектура

### Класс Request
Основной класс для работы с HTTP запросами. Использует кэширование параметров для избежания повторного парсинга.

### Класс HttpServer
HTTP сервер, который:
- Парсит входящие запросы
- Извлекает path и query параметры
- Находит подходящий хендлер по пути (без query)
- Обрабатывает запросы в отдельных потоках

### Интерфейс Handler
Функциональный интерфейс для обработки запросов.

## Особенности реализации

1. **Поиск хендлеров:** Хендлеры ищутся по пути без query параметров. Так хендлер для `/messages` будет обрабатывать и `/messages?last=10`.

2. **Кэширование:** Параметры парсятся один раз и кэшируются для повторного использования.

3. **Кодировка:** Все параметры корректно обрабатываются в UTF-8.

4. **Многопоточность:** Каждый запрос обрабатывается в отдельном потоке.

5. **POST параметры:** Поддержка application/x-www-form-urlencoded форм.

## Планы развития

- [ ] Поддержка multipart/form-data (задача со звездочкой)
- [ ] Улучшенная обработка ошибок
- [ ] Логирование
- [ ] Конфигурация через файл
- [ ] Статические файлы
- [ ] WebSocket поддержка