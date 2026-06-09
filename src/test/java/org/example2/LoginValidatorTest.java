package org.example2;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LoginValidatorTest {
    private LoginValidator loginValidator;

    @BeforeEach
    void setUp() {
        Map<String, String> users = Map.of("User1", "Password1%!");
        loginValidator = new LoginValidator(users);
    }

    @AfterEach
    void tearDown() {
        System.out.println("Test completed!");
    }

    /***
     * AAA - Arrange-Act-Assert
     */

    @Test
    void successfulLoginReturnsTrue() {
        //Act
        boolean result = loginValidator.authenticate("User1", "Password1%!");
        //Assert
        assertTrue(result, "Authentication should return true for valid credentials");

    }

    @Test
    void wrongPasswordReturnsFalse() {
        boolean result = loginValidator.authenticate("TAQC_master1", "Wrong_Pass1%!");
        assertFalse(result, "Authentication should return false for incorrect password");
    }

    @Test
            // Junit5
    void nullLoginThrowException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loginValidator.authenticate(null, "Password1%!"),
                "Should throw IllegalArgumentException for null login" // Повідомлення в кінці
        );

        assertEquals("null login", exception.getMessage());
    }

    //Junit4
//    @Test(expected = IllegalArgumentException.class)
//    public void nullLoginThrowException() {
//        loginValidator.authenticate(null, "Password1%!");
//    }
}