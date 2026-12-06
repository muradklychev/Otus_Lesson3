package test.java;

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
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FullscreenLoginTest {
    private static final Logger log = LogManager.getLogger(FullscreenLoginTest.class);
    private WebDriver driver;
    private WebDriverWait wait;
    @BeforeEach
    public void setUp() {
        log.info("Запуск Chrome в полноэкранном режиме");
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--start-fullscreen");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        log.info("Браузер запущен");
    }
    @Test
    public void loginShouldBeSuccessful() {
        log.info("Открываю страницу https://the-internet.herokuapp.com/login");
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement username = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("username")));
        username.sendKeys("tomsmith");
        log.info("Ввёл логин tomsmith");
        WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("password")));
        password.sendKeys("SuperSecretPassword!");
        log.info("Ввёл пароль ******");
        driver.findElement(By.cssSelector("button.radius")).click();
        log.info("Нажал кнопку Login");
        WebElement successBanner = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div#flash.flash.success")));
        log.info("Текст баннера: {}", successBanner.getText());
        assertTrue(successBanner.getText().contains("You logged into a secure area!"),
                "Должно появиться сообщение об успешном входе");
        String bannerTextFromJs = (String) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].textContent;", successBanner);
        log.info("Текст баннера через javascript: {}", bannerTextFromJs.trim());
        assertTrue(bannerTextFromJs.contains("You logged into a secure area!"),
                "Баннер должен подтверждать успешный вход");
        String currentUrl = driver.getCurrentUrl();
        log.info("Текущий url: {}", currentUrl);
        assertEquals("https://the-internet.herokuapp.com/secure", currentUrl,
                "После успешного логина должен открыться /secure");
        log.info("Тест прошёл: авторизация под tomsmith успешна");
    }
    @AfterEach
    public void tearDown() {
        log.info("Закрываю браузер");
        if (driver != null) {
            driver.quit();
        }
    }
}