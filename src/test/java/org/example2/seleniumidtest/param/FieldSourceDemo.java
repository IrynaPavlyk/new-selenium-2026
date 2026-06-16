package org.example2.seleniumidtest.param;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FieldSourceDemo {
    //1. Data source as a static list (List)
    static List<String> staticStringList = List.of("apple", "banana", "cherry");

    @ParameterizedTest
    @FieldSource("staticStringList")
    void testWithStaticList(String fruit) {
        assertNotNull(fruit);
        assertTrue(fruit.length() > 0);
    }

    //2. Data source a s a static array
    static int[] staticArray = {1, 2, 3, 4, 5};

    @ParameterizedTest
    @FieldSource("staticIntArray")
    void tetsWithStaticArray(int number) {
        assertTrue(number > 0);
    }

    //3. Using a field from another class (FQN#fieldName)
    @ParameterizedTest
    @FieldSource("org.example2.PasswordTestData#invalidPasswordsField")
    void testWithExternalField(String password, String expectedMessage) {
        assertNotNull(password);
        assertNotNull(expectedMessage);
    }

    //Note: @FieldSource also supports non-static fields
    //if the test lifecycle is set to @TestInstance(Lifecycle.PER_CLASS)
    //or if the field iss accessible int the execution context.
}
