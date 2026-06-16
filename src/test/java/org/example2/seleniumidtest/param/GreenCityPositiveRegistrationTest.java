package org.example2.seleniumidtest.param;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class GreenCityPositiveRegistrationTest {
    private static WebDriver driver;
    private static ChromeOptions options = new ChromeOptions();

    @BeforeAll
    static void setUpAll() {

        if (System.getenv("GITHUB_ACTIONS") != null) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        options.addArguments("--lang=eng-GB");
    }

    @BeforeEach
    public void setUp() {
        driver.manage().deleteAllCookies();
        driver.navigate().to("https://www.greencity.cx.ua/#/greenCity");
        sleep(5000);
        driver.findElement(By.cssSelector(".header_sign-up-btn > span")).click();
    }

    public static Stream<Arguments> validRegistrationData() {
        return Stream.of(
                Arguments.of("Valid registration data", generateUniqueEmail(), "TestUser119", "ValidPass123!", "ValidPass123!"),
                Arguments.of("Another valid registration",generateUniqueEmail(), "TestUser219", "AnotherValidPass123!", "AnotherValidPass123!" )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRegistrationData")
    @DisplayName("Successful registration should show confirmation")
    void successfulRegistrationShowConfirm(String scenario, String email,String firstName,String password, String confirmPassword) {
        fillRegistrationForm(email, firstName, password, confirmPassword);
        sleep(1000);
        clickSignUpButton();
        sleep(2000);
        WebElement snackbar = driver.findElement(By.cssSelector(".mat-mdc-snack-bar-action"));

        assertTrue(snackbar.isDisplayed(), "Snackbar should be displayed after successful registration");
    }

    private void clickSignUpButton() {
        driver.findElement(By.cssSelector(".greenStyle")).click();
    }

//    @Test
//    public void newLoginTest() {
//        driver.findElement(By.cssSelector(".greenStyle")).click();
//        sleep(1000);
//        WebElement snackbar = driver.findElement(By.cssSelector(".mat-mdc-snack-bar-action"));
//
//        assertTrue(snackbar.isDisplayed(), "Snackbar should be displayed after registration form submit");
//    }

    private void fillRegistrationForm(String email,String firstName,String password, String confirmPassword) {
        WebElement emailInput = driver.findElement(By.id("email"));
        emailInput.clear();
        emailInput.sendKeys(email);

        WebElement firstNameInput = driver.findElement(By.id("firstName"));
        firstNameInput.clear();
        firstNameInput.sendKeys(firstName);

        WebElement passwordInput = driver.findElement(By.id("password"));
        passwordInput.clear();
        passwordInput.sendKeys(password);

        WebElement repeatPasswordInput = driver.findElement(By.id("repeatPassword"));
        repeatPasswordInput.clear();
        repeatPasswordInput.sendKeys(confirmPassword);
    }
    @AfterAll
    public static void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private static String generateUniqueEmail() {
        String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder email = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            email.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        email.append("@gmail.com");
        return email.toString();
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
