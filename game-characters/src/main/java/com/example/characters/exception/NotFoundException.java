package com.example.characters.exception;

/**
 * Своё исключение: объект с таким id не найден в базе.
 * Наследуется от RuntimeException, поэтому его не нужно объявлять в throws.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
