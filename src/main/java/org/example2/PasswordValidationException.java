package org.example2;

/**
 * Виняток, який викидається, якщо пароль не відповідає вимогам безпеки.
 */
public class PasswordValidationException extends RuntimeException {

    // Базовий конструктор без параметрів
    public PasswordValidationException() {
        super();
    }

    // Найпопулярніший конструктор для передачі повідомлення про помилку
    public PasswordValidationException(String letters) {
        super(letters);
    }

    // Конструктор для передачі повідомлення та причини (іншого винятку)
    public PasswordValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}