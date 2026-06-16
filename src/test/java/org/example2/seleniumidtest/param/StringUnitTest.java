package org.example2.seleniumidtest.param;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class StringUnitTest {

    @ParameterizedTest
@MethodSource("org.example2.StringParams#blankStrings")
void shouldReturnTrueForNullOrBlankStringsExternalSource(String input) {
    assertTrue(input ==null || input.trim().isEmpty());
    }
}
