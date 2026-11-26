package base;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.CandidateResultPage;
import pages.CandidateResultPage.Candidate;
import utils.ExtentManager;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

/** Supplies a candidate through the demo's authenticated application API when enabled. */
public final class CandidateTestData {

    private CandidateTestData() {
    }

    public static boolean hasVacancyAndStatus(Candidate candidate) {
        return !candidate.name().isBlank() && hasOpenVacancy(candidate) && !candidate.status().isBlank();
    }

    public static boolean hasOpenVacancy(Candidate candidate) {
        return !candidate.vacancy().isBlank() && !candidate.vacancy().endsWith(" (Closed)");
    }

    public static void prepareIfMissing(WebDriver driver, CandidateResultPage results) {
        if (!Boolean.getBoolean("seedDemoData")
                || results.getCandidates().stream().anyMatch(CandidateTestData::hasVacancyAndStatus)) {
            return;
        }

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(90));
        Map<?, ?> outcome = (Map<?, ?>) ((JavascriptExecutor) driver).executeAsyncScript("""
                const [suffix, done] = arguments;
                const base = '/web/index.php/api/v2';

                async function request(path, body) {
                    const response = await fetch(base + path, {
                        method: body ? 'POST' : 'GET',
                        headers: {'Accept': 'application/json', 'Content-Type': 'application/json'},
                        body: body ? JSON.stringify(body) : undefined,
                        signal: AbortSignal.timeout(25000)
                    });
                    const result = await response.json();
                    if (!response.ok) {
                        throw new Error(path + ' returned HTTP ' + response.status + ': '
                            + JSON.stringify(result.error ?? {}));
                    }
                    return result.data;
                }

                async function createSample() {
                    const vacancies = await request('/recruitment/vacancies?limit=50');
                    let vacancy = vacancies.find(record => record.status === true);
                    if (!vacancy) {
                        const [jobTitles, employees] = await Promise.all([
                            request('/admin/job-titles?limit=50'),
                            request('/pim/employees?limit=1')
                        ]);
                        let jobTitle = jobTitles.find(record => !record.isDeleted);
                        if (!jobTitle) {
                            jobTitle = await request('/admin/job-titles', {title: 'QA Demo ' + suffix});
                        }
                        let manager = employees[0];
                        if (!manager) {
                            manager = await request('/pim/employees', {
                                firstName: 'Demo', lastName: 'Manager', employeeId: 'QA' + suffix
                            });
                        }
                        vacancy = await request('/recruitment/vacancies', {
                            name: 'Demo QA Vacancy ' + suffix,
                            jobTitleId: jobTitle.id,
                            employeeId: manager.empNumber,
                            numOfPositions: 1,
                            status: true,
                            isPublished: false
                        });
                    }

                    const firstName = 'Demo' + suffix;
                    await request('/recruitment/candidates', {
                        firstName,
                        lastName: 'Candidate',
                        email: 'demo.' + suffix + '@example.com',
                        vacancyId: vacancy.id
                    });
                    return {name: firstName + ' Candidate'};
                }

                createSample().then(done).catch(error => done({error: String(error.message)}));
                """, suffix);

        if (outcome.containsKey("error")) {
            throw new AssertionError("Could not prepare a demo candidate: " + outcome.get("error"));
        }
        String name = (String) outcome.get("name");
        driver.navigate().refresh();
        new WebDriverWait(driver, Duration.ofSeconds(25)).until(browser ->
                results.getCandidates().stream().anyMatch(candidate ->
                        candidate.name().equals(name) && hasVacancyAndStatus(candidate)));
        ExtentManager.getTest().info("Created sample candidate " + name + " with an active vacancy and status.");
    }
}
