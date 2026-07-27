package org.example2.mod10.core;

import lombok.extern.slf4j.Slf4j;
import org.junit.platform.commons.logging.Logger;
import org.junit.platform.commons.logging.LoggerFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@Slf4j
public abstract class BasePage {

   // private static final Logger logger = LoggerFactory.getLogger(BasePage.class);
    // якщо є lombok, то цей рядок не потрібно
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    protected WebElement waitForVisible(By locator) {
        log.debug("Waiting for visibility of element located by: {}", locator);
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        log.debug("Element located by: {} is now visible.", locator);
        return element;
    }

    protected void click(By locator) {
        log.debug("Waiting for element to be clickable located by: {}", locator);
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        log.debug("Clicked on element located by: {}", locator);
    }

    private String maskSensitiveInfo(By locator, String text) {
        return locator.toString().toLowerCase().contains("password") ? "***" : text;
    }

    protected void type(By locator, String text) {
        //Mask for logging sensitive information like passwords
        log.debug("Typing text info element located by: {}. Text {}", locator, maskSensitiveInfo(locator, text));
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected boolean isElementPresent(By locator) {
        boolean result = !driver.findElements(locator).isEmpty();
        log.debug("Element located by {} is present: {}", locator,result);
        return result;
    }

    protected boolean isVisible(By locator) {
        boolean result = waitForVisible(locator).isDisplayed();
        log.debug("Element located by {} is visible: {}", locator, result);
        return result;
    }
}
