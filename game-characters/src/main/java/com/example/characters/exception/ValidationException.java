package com.example.characters.exception;

/**
 * Своё исключение: данные не прошли проверку бизнес-правил
 * (например, уровень больше 100 или имя уже занято).
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
