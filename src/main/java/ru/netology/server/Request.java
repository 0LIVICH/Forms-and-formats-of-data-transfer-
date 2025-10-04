package ru.netology.server;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Класс для обработки HTTP запроса
 * Поддерживает извлечение Query параметров и параметров из тела запроса
 */
public class Request {
    private final String method;
    private final String path;
    private final String queryString;
    private final String contentType;
    private final Map<String, String> headers;
    private final String body;
    
    // Кэшированные параметры для избежания повторного парсинга
    private List<NameValuePair> queryParams;
    private List<NameValuePair> postParams;

    public Request(String method, String path, Map<String, String> headers, String body) {
        this.method = method;
        this.headers = headers;
        this.body = body;
        this.contentType = headers.getOrDefault("Content-Type", "");
        
        // Разделяем path и query string
        int queryIndex = path.indexOf('?');
        if (queryIndex != -1) {
            this.path = path.substring(0, queryIndex);
            this.queryString = path.substring(queryIndex + 1);
        } else {
            this.path = path;
            this.queryString = null;
        }
    }

    /**
     * Возвращает HTTP метод запроса
     */
    public String getMethod() {
        return method;
    }

    /**
     * Возвращает путь запроса без query параметров
     */
    public String getPath() {
        return path;
    }

    /**
     * Возвращает полный путь запроса с query параметрами
     */
    public String getFullPath() {
        return queryString != null ? path + "?" + queryString : path;
    }

    /**
     * Возвращает значение query параметра по имени
     * @param name имя параметра
     * @return значение параметра или null, если параметр не найден
     */
    public String getQueryParam(String name) {
        if (queryString == null || queryString.isEmpty()) {
            return null;
        }
        
        if (queryParams == null) {
            parseRequestBody();
        }
        
        return queryParams.stream()
                .filter(param -> param.getName().equals(name))
                .map(NameValuePair::getValue)
                .findFirst()
                .orElse(null);
    }

    /**
     * Возвращает список всех query параметров
     * @return список NameValuePair объектов
     */
    public List<NameValuePair> getQueryParams() {
        if (queryParams == null) {
            parseRequestBody();
        }
        return List.copyOf(queryParams);
    }

    /**
     * Возвращает значение параметра из тела запроса (для POST/PUT методов)
     * @param name имя параметра
     * @return значение параметра или null, если параметр не найден
     */
    public String getPostParam(String name) {
        if (!isFormData()) {
            return null;
        }
        
        if (postParams == null) {
            parseRequestBody();
        }
        
        return postParams.stream()
                .filter(param -> param.getName().equals(name))
                .map(NameValuePair::getValue)
                .findFirst()
                .orElse(null);
    }

    /**
     * Возвращает список всех параметров из тела запроса
     * @return список NameValuePair объектов
     */
    public List<NameValuePair> getPostParams() {
        if (!isFormData()) {
            return List.of();
        }
        
        if (postParams == null) {
            parseRequestBody();
        }
        return List.copyOf(postParams);
    }

    /**
     * Проверяет, является ли контент формой (application/x-www-form-urlencoded)
     */
    private boolean isFormData() {
        return contentType.contains("application/x-www-form-urlencoded");
    }

    /**
     * Парсит тело запроса и извлекает параметры
     */
    private void parseRequestBody() {
        // Парсим query параметры
        if (queryString != null && !queryString.isEmpty()) {
            queryParams = URLEncodedUtils.parse(queryString, StandardCharsets.UTF_8);
        } else {
            queryParams = List.of();
        }
        
        // Парсим параметры из тела запроса, если это форма
        if (isFormData() && body != null && !body.isEmpty()) {
            postParams = URLEncodedUtils.parse(body, StandardCharsets.UTF_8);
        } else {
            postParams = List.of();
        }
    }

    /**
     * Возвращает заголовок по имени
     */
    public String getHeader(String name) {
        return headers.get(name);
    }

    /**
     * Возвращает все заголовки
     */
    public Map<String, String> getHeaders() {
        return headers;
    }

    /**
     * Возвращает тело запроса
     */
    public String getBody() {
        return body;
    }

    /**
     * Возвращает Content-Type заголовок
     */
    public String getContentType() {
        return contentType;
    }

    @Override
    public String toString() {
        return String.format("Request{method='%s', path='%s', queryString='%s', contentType='%s'}", 
                           method, path, queryString, contentType);
    }
}
