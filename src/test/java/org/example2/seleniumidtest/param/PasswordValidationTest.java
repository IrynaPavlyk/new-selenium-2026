package org.example2.seleniumidtest.param;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordValidationTest {
    private static final Pattern passwordValidationPattern = Pattern.compile(
            "^(?=.+[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$_\\-!%*#?&])[A-Za-z\\d@$_\\-!#*?&%]{8,20}$");

    public static boolean isValidPassword(String password) {
        return password != null && password.matches(passwordValidationPattern.pattern());
    }

    @ParameterizedTest
    @DisplayName("Valid password should be accepted")
    @ValueSource(strings = {"Ab1!cdef", "ValidPass123!", "A1@bcdefg", "Ab1!cdefAb1!cdef124#"})
    void shouldAcceptValidPassword(String password) {
        assertTrue(isValidPassword(password), "Password should be valid " + password);
    }

    @ParameterizedTest
    @ValueSource(strings = {"shot1A!", "nouppercase1!", "NOLOWERCASE1!", "aaaaa_Aa", "1_678#47",
            "NoSpecialChar1", "ThisPasswordIsWayTooLong123!" })
    @DisplayName("Invalid password should be rejected")
    void shouldFailWhenPasswordIsInvalid(String password) {
        assertFalse(isValidPassword(password), "Password should be invalid " + password);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("Invalid password when null or empty")
    void shouldFailWhenPasswordIsNullOrEmpty(String password) {
        assertFalse(isValidPassword(password), "Password should be invalid when null or empty");
    }
}