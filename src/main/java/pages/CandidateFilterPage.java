package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Field interactions for the Candidates search form. */
public class CandidateFilterPage {

    private static final String CANDIDATE_NAME = "Candidate Name";
    private static final By NAME = field(CANDIDATE_NAME, "//input");
    private static final By KEYWORDS = field("Keywords", "//input");

    private final WebDriverWait wait;
    private final Keys selectAll;

    public CandidateFilterPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        Platform platform = ((HasCapabilities) driver).getCapabilities().getPlatformName();
        this.selectAll = platform != null && platform.is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
    }

    public void enterCandidateName(String name) {
        replaceText(NAME, name);
    }

    public void selectCandidate(String fullName) {
        // Query by first name so punctuation and middle names do not prevent a match.
        enterCandidateName(fullName.split("\\s+", 2)[0]);
        chooseOption(CANDIDATE_NAME, fullName);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                field(CANDIDATE_NAME, "//*[@role='listbox']")));
    }

    public void waitForNoCandidateSuggestions() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                field(CANDIDATE_NAME, "//*[@role='option' and normalize-space(.)='No Records Found']")));
    }

    public String getCandidateNameError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                field(CANDIDATE_NAME, "//span[contains(@class,'oxd-input-field-error-message')]"))).getText();
    }

    public void enterKeywords(String keywords) {
        replaceText(KEYWORDS, keywords);
    }

    public void selectOption(String label, String value) {
        wait.until(ExpectedConditions.elementToBeClickable(
                field(label, "//div[contains(@class,'oxd-select-text')]"))).click();
        chooseOption(label, value);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(selectedOption(label), value));
    }

    public String getSelectedOption(String label) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(selectedOption(label))).getText();
    }

    public String getCandidateName() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(NAME)).getDomProperty("value");
    }

    public String getKeywords() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(KEYWORDS)).getDomProperty("value");
    }

    private void chooseOption(String label, String text) {
        By options = field(label, "//*[@role='option']");
        wait.until(currentDriver -> currentDriver.findElements(options).stream()
                .filter(option -> option.isDisplayed() && option.getText().replaceAll("\\s+", " ").trim().equals(text))
                .findFirst()
                .orElse(null)).click();
    }

    private void replaceText(By locator, String text) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(locator));
        input.sendKeys(Keys.chord(selectAll, "a"), text);
    }

    private static By selectedOption(String label) {
        return field(label, "//div[contains(@class,'oxd-select-text-input')]");
    }

    private static By field(String label, String target) {
        return By.xpath("//div[contains(@class,'orangehrm-candidate-page')]"
                + "//div[contains(@class,'oxd-input-group')][div/label[normalize-space(.)='" + label + "']]"
                + target);
    }
}
