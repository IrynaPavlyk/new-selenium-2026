package org.example2.seleniumidtest.param;

import org.example2.CustomArgumentsProvider;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ArgumentSourceDemo {

    @ParameterizedTest(name = "{index} => fruit=''{0}'', lenght={1}")
    @ArgumentsSource(CustomArgumentsProvider.class)
    void testWithCustomArgumentsProvider(String fruit, int expectedLength) {
        assertNotNull(fruit);
        assertEquals(expectedLength, fruit.length());
    }
}
