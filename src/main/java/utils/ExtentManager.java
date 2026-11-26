package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Manages ExtentReports initialization, per-test ExtentTest instances, screenshot capture, and flushing.
 */
public class ExtentManager {

    private static final String REPORTS_DIR = "reports";
    private static final String REPORT_PATH = REPORTS_DIR + File.separator + "ExtentReport.html";
    private static final String SCREENSHOTS_DIR = REPORTS_DIR + File.separator + "screenshots";

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThreadLocal = new ThreadLocal<>();

    private ExtentManager() {
        // Utility class
    }

    /**
     * Initializes and returns the singleton ExtentReports instance.
     */
    public static synchronized ExtentReports getExtentReports() {
        if (extent == null) {
            File reportsFolder = new File(REPORTS_DIR);
            if (!reportsFolder.exists()) {
                reportsFolder.mkdirs();
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(REPORT_PATH);
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setDocumentTitle("OrangeHRM Add Employee Automation Report");
            sparkReporter.config().setReportName("OrangeHRM PIM - Add Employee Test Execution Report");
            sparkReporter.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            extent.setSystemInfo("Project", "OrangeHRM Add Employee Automation Testing");
            extent.setSystemInfo("Application URL", "https://opensource-demo.orangehrmlive.com/");
            extent.setSystemInfo("Browser", "Google Chrome");
            extent.setSystemInfo("Framework", "Selenium WebDriver + TestNG + POM");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extent;
    }

    /**
     * Creates a new ExtentTest node for the current test method and binds it to the current thread.
     */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = getExtentReports().createTest(testName, description);
        testThreadLocal.set(test);
        return test;
    }

    /**
     * Returns the ExtentTest instance associated with the current thread.
     */
    public static ExtentTest getTest() {
        return testThreadLocal.get();
    }

    /**
     * Clears the current thread's ExtentTest reference.
     */
    public static void removeTest() {
        testThreadLocal.remove();
    }

    /**
     * Flushes all accumulated test logs to the HTML report file.
     */
    public static synchronized void flushReports() {
        if (extent != null) {
            extent.flush();
        }
    }

    /**
     * Captures a PNG screenshot for the given test and returns a path relative to the reports directory.
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            return null;
        }
        try {
            File screenshotsFolder = new File(SCREENSHOTS_DIR);
            if (!screenshotsFolder.exists()) {
                screenshotsFolder.mkdirs();
            }
            String safeName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String fileName = safeName + "_" + timestamp + ".png";

            File sourceFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path destinationPath = Paths.get(SCREENSHOTS_DIR, fileName);
            Files.copy(sourceFile.toPath(), destinationPath, StandardCopyOption.REPLACE_EXISTING);
            return "screenshots/" + fileName;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
