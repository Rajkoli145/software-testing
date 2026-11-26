package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Manages WebDriver lifecycle for Chrome browser using ThreadLocal for safe execution.
 */
public class DriverFactory {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static volatile boolean driverBinaryReady = false;

    private DriverFactory() {
        // Utility class
    }

    /**
     * Returns the current thread's WebDriver instance, creating a new ChromeDriver if none exists.
     */
    public static WebDriver getDriver() {
        if (driverThreadLocal.get() == null) {
            if (!driverBinaryReady) {
                synchronized (DriverFactory.class) {
                    if (!driverBinaryReady) {
                        WebDriverManager.chromedriver().setup();
                        driverBinaryReady = true;
                    }
                }
            }
            ChromeOptions options = new ChromeOptions();
            options.setPageLoadStrategy(PageLoadStrategy.EAGER);
            options.addArguments("--start-maximized");
            options.addArguments("--remote-allow-origins=*");
            options.addArguments("--disable-dev-shm-usage");
            if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
                options.addArguments("--headless=new");
                options.addArguments("--window-size=1920,1080");
            }
            WebDriver driver = new ChromeDriver(options);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
            driverThreadLocal.set(driver);
        }
        return driverThreadLocal.get();
    }

    /**
     * Quits the active WebDriver instance and clears ThreadLocal storage.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}
