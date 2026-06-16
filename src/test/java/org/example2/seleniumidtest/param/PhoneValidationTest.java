
package org.example2.seleniumidtest.param;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.ValueSources;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PhoneValidationTest {
    private static final Pattern phoneRegex = Pattern.compile("\\+?(?:[0-9] ?){6,14}[0-9]$");

    public static boolean validatePhone(String phone) {
        return phone != null && phoneRegex.matcher(phone).matches();
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = { "  ", "\n", "\t"})
    void shouldFailForEmptyOrBlankValues(String phone) {
        assertFalse(validatePhone(phone));
    }

    @ParameterizedTest
    @ValueSources({
            @ValueSource(strings = {"555 555 55 55", "55 555 55", "55555 55555 5555"}),
            @ValueSource(strings = {"0951234567", "0981234567", "073 123 45 68"}),
            @ValueSource(strings = {"+38 0951234567", "+360981234567", "+45 073 123 45 68"})
    })
    void shouldProcessValidationPhones(String phone) {
        assertTrue(validatePhone(phone));
    }

    @ParameterizedTest
    @ValueSource(strings = {"555", "@+15555555555", "test"})
    void testProcessInvalidPhones(String phone) {
        assertFalse(validatePhone(phone));
    }
}
