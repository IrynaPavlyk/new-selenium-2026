package org.example2.seleniumidtest.param;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class EnumSorceTest {
    enum Size {
        XXS, XS, S, M, L, XL, XXL
    }

    @ParameterizedTest
    @EnumSource(value = Size.class, names = {"S", "M", "L"})
    void shouldAcceptValidSize(Size size) {
        assertTrue(
                size == Size.S ||
                        size == Size.M ||
                        size == Size.L, "Size should be valid: " + size);
    }

    @ParameterizedTest
    @EnumSource(value = Size.class, mode = EnumSource.Mode.EXCLUDE, names = {"XXS", "XS", "XL", "XXL"})
    void shouldFailWhenSizeIsNotValid(Size size) {
        assertTrue(
                size == Size.S ||
                        size == Size.M ||
                        size == Size.L, "Size should be valid: " + size);
    }
}
