package org.example2.seleniumidtest.param;

import org.example2.PasswordValidationException;
import org.example2.PasswordValidator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ExpectedExceptionTest {
    private final PasswordValidator validator = new PasswordValidator();

    @ParameterizedTest
    @CsvSource({
            "Password must be at least 8 characters long",
            "short, Password must be at least 8 characters long",
            "no_digit_A, Password does not meet complexity requirements",
            "12345678, Password does not meet complexity requirements"
    })
    void shouldThrowExceptionForInvalidPassword(String password, String expectedMessage) {
        PasswordValidationException exception = assertThrows(
                PasswordValidationException.class,
                () -> validator.validate(password)
        );

        assertEquals(expectedMessage, exception.getMessage());
    }

    @ParameterizedTest(name = "{index} => password=''{0}'', expectedMessage=''{1}''")
    @MethodSource("provideInvalidPasswords")
    void shouldThrowExceptionForInvalidPasswordWithMethodSource(String password, String expectedMessage) {
        PasswordValidationException exception = assertThrows(
                PasswordValidationException.class,
                () -> validator.validate(password)
        );

        assertEquals(expectedMessage, exception.getMessage());
    }

    private static Stream<Arguments> provideInvalidPasswords() {
        return Stream.of(
                Arguments.of(null, "Password must be at least 8 characters long"),
                Arguments.of("123", "Password must be at least 8 characters long"),
                Arguments.of("noSpecialChar1", "Password does not meet complexity requirements"),
                Arguments.of("NOSPECIALCHAR_1", "Password does not meet complexity requirements")
        );
    }
}
