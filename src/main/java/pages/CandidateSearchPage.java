package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Navigation and form actions for Recruitment > Candidates. */
public class CandidateSearchPage {

    private static final By CANDIDATES_TAB = By.xpath("//a[normalize-space()='Candidates']");
    private static final By SEARCH = By.cssSelector(".orangehrm-candidate-page button[type='submit']");
    private static final By RESET = By.cssSelector(".orangehrm-candidate-page button[type='reset']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CandidateSearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void open() {
        new NavigationBar(driver).openRecruitment();
        wait.until(ExpectedConditions.elementToBeClickable(CANDIDATES_TAB));
        if (!driver.getCurrentUrl().contains("/recruitment/viewCandidates")) {
            driver.findElement(CANDIDATES_TAB).click();
        }
        wait.until(ExpectedConditions.urlContains("/recruitment/viewCandidates"));
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH));
    }

    public boolean isDisplayed() {
        return driver.getCurrentUrl().contains("/recruitment/viewCandidates")
                && driver.findElement(SEARCH).isDisplayed();
    }

    public void submit() {
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH)).click();
    }

    public void search(CandidateResultPage results) {
        WebElement previousSummary = results.waitUntilReady();
        submit();
        results.waitForRefresh(previousSummary);
    }

    public void reset(CandidateResultPage results) {
        WebElement previousSummary = results.waitUntilReady();
        wait.until(ExpectedConditions.elementToBeClickable(RESET)).click();
        results.waitForRefresh(previousSummary);
    }
}
