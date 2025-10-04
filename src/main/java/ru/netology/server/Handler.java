package ru.netology.server;

/**
 * Функциональный интерфейс для обработки HTTP запросов
 */
@FunctionalInterface
public interface Handler {
    /**
     * Обрабатывает HTTP запрос
     * @param request объект запроса
     * @return строка ответа
     */
    String handle(Request request);
}
