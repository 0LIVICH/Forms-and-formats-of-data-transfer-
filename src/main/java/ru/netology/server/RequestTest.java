package ru.netology.server;

import java.util.Map;

/**
 * Простой тест для проверки функциональности Request класса
 */
public class RequestTest {
    public static void main(String[] args) {
        System.out.println("Тестирование класса Request...");
        
        // Тест 1: Запрос с query параметрами
        Map<String, String> headers = Map.of("Content-Type", "text/html");
        Request request1 = new Request("GET", "/messages?last=10&id=5", headers, "");
        
        System.out.println("Тест 1: Query параметры");
        System.out.println("Путь: " + request1.getPath()); // должен быть "/messages"
        System.out.println("last параметр: " + request1.getQueryParam("last")); // должен быть "10"
        System.out.println("id параметр: " + request1.getQueryParam("id")); // должен быть "5"
        System.out.println("несуществующий параметр: " + request1.getQueryParam("nonexistent")); // должен быть null
        
        var allParams = request1.getQueryParams();
        System.out.println("Все query параметры:");
        allParams.forEach(param -> 
            System.out.println("  " + param.getName() + " = " + param.getValue()));
        
        System.out.println();
        
        // Тест 2: POST запрос с формой
        Map<String, String> formHeaders = Map.of("Content-Type", "application/x-www-form-urlencoded");
        Request request2 = new Request("POST", "/form", formHeaders, "name=Иван&email=ivan@example.com&message=Тест");
        
        System.out.println("Тест 2: POST параметры");
        System.out.println("name из формы: " + request2.getPostParam("name")); // должен быть "Иван"
        System.out.println("email из формы: " + request2.getPostParam("email")); // должен быть "ivan@example.com"
        System.out.println("message из формы: " + request2.getPostParam("message")); // должен быть "Тест"
        
        var allPostParams = request2.getPostParams();
        System.out.println("Все POST параметры:");
        allPostParams.forEach(param -> 
            System.out.println("  " + param.getName() + " = " + param.getValue()));
        
        System.out.println();
        
        // Тест 3: Запрос без параметров
        Request request3 = new Request("GET", "/messages", Map.of(), "");
        System.out.println("Тест 3: Запрос без параметров");
        System.out.println("Путь: " + request3.getPath()); // должен быть "/messages"
        System.out.println("Query параметры пусты: " + request3.getQueryParams().isEmpty()); // должен быть true
        System.out.println("POST параметры пусты: " + request3.getPostParams().isEmpty()); // должен быть true
        
        System.out.println("\nВсе тесты завершены!");
    }
}
