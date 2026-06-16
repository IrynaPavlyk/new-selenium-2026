package org.example2.seleniumidtest.param;

import org.example2.PasswordValidationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Month;
import java.util.stream.Stream;

import static org.example2.seleniumidtest.param.PasswordValidationTest.isValidPassword;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

public class MethodSourceTest {
    @ParameterizedTest(name = "{index} => number{0}, month={1}")
    @MethodSource
    void monthNames(int month,String name) {
        assertEquals(name,
                Month.of(month).toString().substring(0, 1).toUpperCase() +
                        Month.of(month).toString().substring(1).toLowerCase());
    }

    private static Stream<Arguments> monthNames() {
        return Stream.of(
                arguments(1, "January"),
                arguments(2, "February"),
                arguments(3, "December") // failed Expected :December   Actual :March
        );
    }

    //Single argument
    @ParameterizedTest
    @MethodSource("provideSimpleInvalidPasswords")
    void shouldRejectInvalidPassword(String password) {
        assertFalse(isValidPassword(password));
    }

    private static Stream<String> provideSimpleInvalidPasswords() {
        return Stream.of("short", "12345678", "no_digit_A", "NoSpecialChar1");
    }

    //Multiple arguments
    @ParameterizedTest
    @MethodSource("provideInvalidPasswords")
    void shouldThrowWithCorrectMessage(String pwd, String expectedMsg) {
        PasswordValidationException ex = assertThrows(PasswordValidationException.class,
                () -> validatePasswordWithException(pwd));
        assertEquals(expectedMsg, ex.getMessage());
    }

    //Stream <Arguments>
    private static Stream<Arguments> provideInvalidPasswords() {
        return Stream.of(Arguments.of("1Aa_", "Password must be at least 8 characters"),
                Arguments.of("aaaaa_Aa", "Password must contain at least one digit"),
                Arguments.of("1_678#47", "Password must contain at least one letter"),
                Arguments.of("12Aser569", "Password must contain at least one special character")
        );
    }

    private void validatePasswordWithException(String password) {
        if (password.length() < 8) {
            throw new PasswordValidationException("Password must be at least 8 characters");
        }
        if (!password.matches(".*\\d.*")) {
            throw new PasswordValidationException("Password must contain at least one digit");
        }
        if (!password.matches(".*[a-zA-Z].*")) {
            throw new PasswordValidationException("Password must contain at least one letter");
        }
        if (password.matches(".*[@$_\\-!%*#?&].*")) {
            throw new PasswordValidationException("Password must contain at least one special character");
        }
    }
}
