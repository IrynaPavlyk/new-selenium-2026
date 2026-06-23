package org.example2.mod09;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class JSInjectDemo {
    private WebDriver driver;



    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(180));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(100));
        driver.get("https://selenium.dev/downloads/");
    }

    @Test
    void jsInject() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        List<WebElement> cookieBtn = driver.findElements(
                By.xpath("//footer[contains(@class,'cookie')]//button"));

        if (!cookieBtn.isEmpty()) {
            cookieBtn.getFirst().click();   // Banner found → dismiss it
            System.out.println("Cookie banner dismissed");
        } else {
            System.out.println("No cookie banner — continuing");
        }

        WebElement section = (WebElement) js.executeScript("return document.getElementById('announcement-banner')");
        assert section != null;
        System.out.println("Section visible: " + section.isDisplayed());
        WebElement browserstack = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(
                "a[href=\"https://seleniumconf.com\"]")));

        WebElement perfecto = driver.findElement(By.cssSelector("a[href=\"https://perfecto.io/\"]"));
        js.executeScript("arguments[0].scrollIntoView(true)", perfecto);
        js.executeScript("arguments[0].click()", browserstack);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
