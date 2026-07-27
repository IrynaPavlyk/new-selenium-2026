package org.example2.mod10.page;

import lombok.extern.slf4j.Slf4j;
import org.example2.mod10.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

@Slf4j
public class HomePage extends BasePage {

    private final By signUpButton = By.cssSelector(".header_sign-up-btn > span");

    public HomePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public RegistrationModal openRegistration() {
        log.info("Clicking on the Sign Up button to open the registration modal");
        click(signUpButton);
        return new RegistrationModal(driver, wait);
    }
}
