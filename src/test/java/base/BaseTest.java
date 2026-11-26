package base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.DriverFactory;
import utils.ExtentManager;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;

public class BaseTest {
    private static final String BASE_URL = "https://opensource-demo.orangehrmlive.com";
    private static final String DASHBOARD_URL = BASE_URL + "/web/index.php/dashboard/index";

    protected WebDriver driver;

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        ExtentManager.getExtentReports();
    }

    @BeforeClass(alwaysRun = true)
    public void setupClass() {
        initAndLogin();
    }

    @BeforeMethod(alwaysRun = true)
    public void setup(Method method, Object[] testData) {
        Test testAnnotation = method.getAnnotation(Test.class);
        String description = (testAnnotation != null) ? testAnnotation.description() : "";
        String testName = method.getName();
        if (testData != null && testData.length > 0) {
            testName = testName + " " + Arrays.toString(testData);
        }

        ExtentTest extentTest = ExtentManager.createTest(testName, description);
        extentTest.log(Status.INFO, "Starting test with active Admin session");

        if (driver == null) {
            initAndLogin();
        } else {
            driver.get(DASHBOARD_URL);
            try {
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='PIM']")));
            } catch (RuntimeException e) {
                extentTest.log(Status.INFO, "Session expired or timed out; re-authenticating");
                DriverFactory.quitDriver();
                initAndLogin();
            }
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        ExtentTest extentTest = ExtentManager.getTest();
        try {
            if (extentTest != null) {
                if (result.getStatus() == ITestResult.FAILURE) {
                    Throwable throwable = result.getThrowable();
                    String errorMsg = (throwable != null) ? throwable.getMessage() : "Test failed";
                    String screenshotPath = ExtentManager.captureScreenshot(driver, result.getName());
                    if (screenshotPath != null) {
                        extentTest.fail("Test Failed: " + errorMsg,
                                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                    } else {
                        extentTest.fail("Test Failed: " + errorMsg);
                    }
                    if (throwable != null) {
                        extentTest.log(Status.FAIL, throwable);
                    }
                } else if (result.getStatus() == ITestResult.SKIP) {
                    Throwable throwable = result.getThrowable();
                    extentTest.skip(throwable != null ? throwable.getMessage() : "Test skipped");
                } else if (result.getStatus() == ITestResult.SUCCESS) {
                    extentTest.pass("Test Passed Successfully");
                }
            }
        } finally {
            ExtentManager.removeTest();
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        DriverFactory.quitDriver();
        driver = null;
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ExtentManager.flushReports();
    }

    private void initAndLogin() {
        RuntimeException lastError = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                driver = DriverFactory.getDriver();
                driver.get(BASE_URL);
                LoginPage loginPage = new LoginPage(driver);
                loginPage.loginAsAdmin();
                return;
            } catch (RuntimeException e) {
                lastError = e;
                DriverFactory.quitDriver();
                driver = null;
            }
        }
        throw lastError;
    }
}
