package config.java;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import config.Config;

public class HeadlessInputTest {
    private static final Logger log = LogManager.getLogger(HeadlessInputTest.class);
    private WebDriver driver;
    private WebDriverWait wait;
    @BeforeEach
    public void setUp() {
        log.info("Запуск Chrome в headless режиме");
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-gpu");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        log.info("Браузер запущен");
    }
    @Test
    public void inputShouldContain42() {
        String inputsUrl = Config.url("/inputs");
        log.info("Открываю страницу {}", inputsUrl);
        driver.get(inputsUrl);
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.example input[type='number']")));
        log.info("Поле ввода найдено");
        input.sendKeys("42");
        log.info("Ввёл в поле значение 42");
        String actualValue = input.getAttribute("value");
        log.info("Значение поля: {}", actualValue);
        assertEquals("42", actualValue);
        String valueFromJs = (String) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].value;", input);
        log.info("Значение поля через javascript: {}", valueFromJs);
        assertEquals("42", valueFromJs);
        log.info("Тест прошёл: поле содержит 42");
    }
    @AfterEach
    public void tearDown() {
        log.info("Закрываю браузер");
        if (driver != null) {
            driver.quit();
        }
    }
}
