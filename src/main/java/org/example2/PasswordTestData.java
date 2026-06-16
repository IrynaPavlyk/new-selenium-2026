package org.example2;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class PasswordTestData {
    /**
     * Статичне поле, що містить тестові дані для @FieldSource.
     */
    public static final Stream<Arguments> invalidPasswordsField = Stream.of(
            Arguments.of("", "Пароль не може бути порожнім"),
            Arguments.of("123", "Пароль занадто короткий"),
            Arguments.of("no_digits_here", "Пароль повинен містити цифру"),
            Arguments.of("NO_LOWER_123", "Пароль повинен містити малу літеру"),
            Arguments.of("noUpper123", "Пароль повинен містити велику літеру")
    );
}
