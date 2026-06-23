package org.example2.mod09;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;
import java.util.List;


class ExampleTest {
    private WebDriver driver;

    @BeforeEach
    void setUp() {
      //  WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get("https://devexpress.github.io/devextreme-reactive/react/grid/docs/guides/paging/");
    }

    @Test
    void seleniumPage() throws InterruptedException {
        List<WebElement> cookieBtn = driver.findElements(
                By.xpath("//footer[contains(@class,'cookie')]//button"));

        if (!cookieBtn.isEmpty()) {
            cookieBtn.getFirst().click();   // Banner found → dismiss it
            System.out.println("Cookie banner dismissed");
        } else {
            System.out.println("No cookie banner — continuing");
        }

    }

    @AfterEach
    void tearDown() {if (driver != null) {driver.quit();}}
}
