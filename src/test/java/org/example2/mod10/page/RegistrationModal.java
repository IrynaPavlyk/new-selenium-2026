package org.example2.mod10.page;

import lombok.extern.slf4j.Slf4j;
import org.example2.mod10.core.BasePage;
import org.example2.mod10.data.RegistrationData;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class RegistrationModal extends BasePage {

    private final By emailField = By.id("email");
    private final By userNameField = By.id("firstName");
    private final By passwordField = By.id("password");
    private final By confirmPasswordField = By.id("repeatPassword");
    private final By submitButton = By.cssSelector("button[type='submit'].greenStyle");
    private final By snackBar = By.cssSelector(".mdc-snackbar__label");
    private final By errorMessage = By.cssSelector(".error-message");
    private final By errorEmailField = By.id("email-err-msg");
    private final By errorNameField = By.xpath("//input[@id='firstName']/following-sibling::div");
    private final By passwordErrorField = By.className("password-not-valid");
    private final By confirmPasswordErrorField = By.id("confirm-err-msg");
    private final By modalContainer = By.cssSelector("app-auth-modal.ng-star-inserted");


    public RegistrationModal(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public RegistrationModal fillRegistrationForm(RegistrationData data) {
        log.debug("Filling registration form for user: {}", data.getUserName());
        type(emailField, data.getEmail());
        type(userNameField, data.getUserName());
        type(passwordField, data.getPassword());
        type(confirmPasswordField, data.getConfirmPassword());
        log.debug("Registration form filled.");
        return this;
    }

    public RegistrationModal fillRegistrationForm(String email, String name, String password, String confirmPassword) {
        type(emailField, email);
        type(userNameField, name);
        type(passwordField, password);
        type(confirmPasswordField, confirmPassword + Keys.TAB);
        return this;
    }

    public RegistrationModal fillRegistrationForm(String emptyString) {
        type(emailField, emptyString);
        type(userNameField, emptyString);
        type(passwordField, emptyString);
        type(confirmPasswordField, emptyString + Keys.TAB);
        return this;
    }

    public void clickSubmitButton() {

        log.info("Submitting the registration form.");
        click(submitButton);
    }

    public boolean isSubmitButtonEnable() {
        boolean result = driver.findElement(submitButton).isEnabled();
        log.debug("Submit button enabled: {}", result);
        return result;
    }

    public boolean isErrorMessageDisplayed() {
        boolean result = isElementPresent(errorMessage) && isVisible(errorMessage);
        log.debug("Error message is displayed {}", result);
        return result;
    }

    public boolean isSnackBarDisplayed() {
        boolean result = waitForVisible(snackBar).isDisplayed();
        log.debug("Snackbar is displayed: {}", result);
        return result;
    }

    public boolean isEmailErrorMessageDisplayed() {
        WebElement error = waitForVisible(errorEmailField);
        return  error.getText().toLowerCase().contains("check") ||
                error.getText().toLowerCase().contains("correctly") ||
                        error.getText().toLowerCase().contains("email");
    }

    public boolean isNameErrorMessageDisplayed() {
        return waitForVisible(errorNameField).getText().toLowerCase().contains("user name");
    }
    public boolean isPasswordErrorMessageDisplayed() {
        WebElement error = waitForVisible(passwordErrorField);
        return error.getText().toLowerCase().contains("password") ||
                error.getText().toLowerCase().contains("from 8 to 20") ||
                error.getText().toLowerCase().contains("special character");
    }

    public boolean isConfirmPasswordErrorMessageDisplayed() {
        WebElement error = waitForVisible(confirmPasswordErrorField);
        return error.getText().toLowerCase().contains("required") ||
                error.getText().toLowerCase().contains("match");
    }

    public boolean isModalDisplayed() {
        boolean result = isElementPresent(modalContainer) && isVisible(modalContainer);
        log.debug("Registration modal is displayed: {}", result);
        return result;
    }
}
