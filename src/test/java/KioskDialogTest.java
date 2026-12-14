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
import static org.junit.jupiter.api.Assertions.assertTrue;
import config.Config;

public class KioskDialogTest {
    private static final Logger log = LogManager.getLogger(KioskDialogTest.class);
    private WebDriver driver;
    private WebDriverWait wait;
    @BeforeEach
    public void setUp() {
        log.info("Запуск Chrome в режиме киоска");
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--kiosk");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        log.info("Браузер запущен");
    }
    @Test
    public void modalDialogShouldOpen() {
        String dialogUrl = Config.url("/dialog");
        log.info("Открываю страницу {}", dialogUrl);
        driver.get(dialogUrl);
        WebElement openModalButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("open-modal")));
        log.info("Кнопка 'Open modal dialog' найдена");
        openModalButton.click();
        log.info("Нажал на кнопку 'Open modal dialog'");
        WebElement modalDialog = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.id("modal-dialog")));
        String openAttribute = modalDialog.getAttribute("open");
        log.info("Атрибут open у dialog: {}", openAttribute);
        assertEquals("true", openAttribute, "Модальное окно должно быть открыто");
        Boolean isVisible = (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].checkVisibility();", modalDialog);
        log.info("Модальное окно видно: {}", isVisible);
        assertTrue(isVisible, "Модальное окно должно быть видно на странице");
        WebElement result = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("result")));
        log.info("Текст на странице: {}", result.getText());
        assertEquals("Modal dialog is open", result.getText(),
                "Страница должна сообщить что модальное окно открыто");
        log.info("Тест прошёл: модальное окно открылось");
    }
    @AfterEach
    public void tearDown() {
        log.info("Закрываю браузер");
        if (driver != null) {
            driver.quit();
        }
    }
}
