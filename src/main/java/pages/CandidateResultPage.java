package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the result summary and visible rows for Recruitment > Candidates. */
public class CandidateResultPage {

    private static final String RESULT_PANEL = ".orangehrm-candidate-page .orangehrm-paper-container";
    private static final By SUMMARY = By.cssSelector(RESULT_PANEL + " .orangehrm-horizontal-padding span");
    private static final By LOADER = By.cssSelector(RESULT_PANEL + " .oxd-table-loader");
    private static final By ROWS = By.cssSelector(RESULT_PANEL + " .oxd-table-body [role='row']");
    private static final By CELLS = By.cssSelector(".oxd-table-cell");
    private static final Pattern RECORD_COUNT = Pattern.compile("\\((\\d+)\\) Records? Found");
    private static final String NO_RECORDS = "No Records Found";

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CandidateResultPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public WebElement waitUntilReady() {
        return wait.until(ExpectedConditions.refreshed(currentDriver -> {
            if (!ExpectedConditions.invisibilityOfElementLocated(LOADER).apply(currentDriver)) {
                return null;
            }
            for (WebElement summary : currentDriver.findElements(SUMMARY)) {
                if (!summary.isDisplayed()) {
                    continue;
                }
                String text = summary.getText().trim();
                if (NO_RECORDS.equals(text) || RECORD_COUNT.matcher(text).matches()) {
                    return summary;
                }
            }
            return null;
        }));
    }

    public void waitForRefresh(WebElement previousSummary) {
        // The summary is removed while OrangeHRM fetches candidates, even when the count is unchanged.
        wait.until(ExpectedConditions.stalenessOf(previousSummary));
        waitUntilReady();
    }

    public boolean isEmpty() {
        return NO_RECORDS.equals(waitUntilReady().getText().trim());
    }

    public int getTotalCount() {
        String summary = waitUntilReady().getText().trim();
        if (NO_RECORDS.equals(summary)) {
            return 0;
        }
        Matcher count = RECORD_COUNT.matcher(summary);
        if (!count.matches()) {
            throw new IllegalStateException("Unrecognized candidate summary: " + summary);
        }
        return Integer.parseInt(count.group(1));
    }

    public List<Candidate> getCandidates() {
        waitUntilReady();
        return wait.ignoring(StaleElementReferenceException.class).until(currentDriver -> {
            List<Candidate> candidates = new ArrayList<>();
            for (WebElement row : driver.findElements(ROWS)) {
                List<WebElement> cells = row.findElements(CELLS);
                // OrangeHRM renders a selection cell before Vacancy, Candidate, Hiring Manager, Date, Status.
                candidates.add(new Candidate(cellText(cells, 2), cellText(cells, 1), cellText(cells, 5)));
            }
            return candidates;
        });
    }

    private String cellText(List<WebElement> cells, int index) {
        return cells.get(index).getText().replaceAll("\\s+", " ").trim();
    }

    public record Candidate(String name, String vacancy, String status) {
        public String valueFor(String field) {
            return switch (field) {
                case "Vacancy" -> vacancy;
                case "Status" -> status;
                default -> throw new IllegalArgumentException("Unsupported candidate filter: " + field);
            };
        }
    }
}
