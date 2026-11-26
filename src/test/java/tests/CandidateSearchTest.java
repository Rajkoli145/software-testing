package tests;

import base.BaseTest;
import base.CandidateTestData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CandidateFilterPage;
import pages.CandidateResultPage;
import pages.CandidateResultPage.Candidate;
import pages.CandidateSearchPage;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public class CandidateSearchTest extends BaseTest {

    private CandidateSearchPage searchPage;
    private CandidateFilterPage filters;
    private CandidateResultPage results;

    @BeforeMethod
    public void openCandidates() {
        searchPage = new CandidateSearchPage(driver);
        searchPage.open();
        filters = new CandidateFilterPage(driver);
        results = new CandidateResultPage(driver);
        results.waitUntilReady();
        CandidateTestData.prepareIfMissing(driver, results);
    }

    @Test(description = "TC01 - Open Recruitment and load the Candidates list")
    public void candidatesPageLoads() {
        Assert.assertTrue(searchPage.isDisplayed(), "Candidates page should be displayed");
        boolean emptyList = results.getTotalCount() == 0;
        Assert.assertEquals(results.isEmpty(), emptyList, "The empty state should match the record count");
        Assert.assertEquals(results.getCandidates().isEmpty(), emptyList,
                "Candidate rows should be visible when the list reports records");
    }

    @Test(description = "TC02 - Find a candidate by selecting a name from autocomplete")
    public void searchByCandidateName() {
        Candidate expected = requireCandidate(candidate -> !candidate.name().isBlank(),
                "a candidate with a name");
        filters.selectCandidate(expected.name());
        searchPage.search(results);

        Assert.assertEquals(results.getTotalCount(), 1, "A candidate selection identifies one record");
        Assert.assertEquals(results.getCandidates().stream().map(Candidate::name).toList(),
                List.of(expected.name()), "Search should return the selected candidate name");
    }

    @DataProvider(name = "candidateFilters")
    public Object[][] candidateFilters() {
        return new Object[][] {{"Vacancy"}, {"Status"}};
    }

    @Test(dataProvider = "candidateFilters", description = "TC03 - Filter candidates by vacancy or status")
    public void searchByIndividualFilter(String field) {
        Candidate sample = requireCandidate(candidate -> field.equals("Vacancy")
                        ? CandidateTestData.hasOpenVacancy(candidate) : !candidate.status().isBlank(),
                field.equals("Vacancy") ? "a candidate with an open vacancy" : "a candidate with a status");
        String value = sample.valueFor(field);
        filters.selectOption(field, value);
        searchPage.search(results);

        List<Candidate> matches = results.getCandidates();
        Assert.assertTrue(matches.contains(sample), "Results should include the sample candidate");
        Assert.assertTrue(matches.stream().allMatch(candidate -> candidate.valueFor(field).equals(value)),
                "Every displayed row should match " + field + " " + value);
    }

    @Test(description = "TC04 - Apply vacancy and status together")
    public void searchByVacancyAndStatus() {
        Candidate sample = requireCandidate(
                CandidateTestData::hasVacancyAndStatus,
                "a candidate with both an open vacancy and a status");
        filters.selectOption("Vacancy", sample.vacancy());
        filters.selectOption("Status", sample.status());
        searchPage.search(results);

        List<Candidate> matches = results.getCandidates();
        Assert.assertTrue(matches.contains(sample), "Results should include the sample candidate");
        Assert.assertTrue(matches.stream().allMatch(candidate ->
                        candidate.vacancy().equals(sample.vacancy())
                                && candidate.status().equals(sample.status())),
                "Every displayed row should match both filters");
    }

    @Test(description = "TC05 - Display an empty list for an unmatched keyword")
    public void unmatchedKeywordReturnsNoRecords() {
        filters.enterKeywords(unmatchedText());
        searchPage.search(results);

        Assert.assertTrue(results.isEmpty(), "An unmatched keyword should show No Records Found");
        Assert.assertEquals(results.getTotalCount(), 0);
        Assert.assertTrue(results.getCandidates().isEmpty());
    }

    @Test(description = "TC06 - Require an autocomplete selection for a candidate name")
    public void unknownCandidateNameIsInvalid() {
        int initialTotal = results.getTotalCount();
        filters.enterCandidateName(unmatchedText());
        filters.waitForNoCandidateSuggestions();
        searchPage.submit();

        Assert.assertEquals(filters.getCandidateNameError(), "Invalid");
        Assert.assertEquals(results.getTotalCount(), initialTotal,
                "An invalid candidate selection should leave the list unchanged");
    }

    @Test(description = "TC07 - Reset search filters and restore the unfiltered candidate list")
    public void resetRestoresCandidateList() {
        List<Candidate> initialCandidates = results.getCandidates();
        int initialTotal = results.getTotalCount();
        initialCandidates.stream().filter(candidate -> !candidate.name().isBlank()).findFirst()
                .ifPresent(candidate -> filters.selectCandidate(candidate.name()));
        initialCandidates.stream().filter(CandidateTestData::hasOpenVacancy).findFirst()
                .ifPresent(candidate -> filters.selectOption("Vacancy", candidate.vacancy()));
        initialCandidates.stream().filter(candidate -> !candidate.status().isBlank()).findFirst()
                .ifPresent(candidate -> filters.selectOption("Status", candidate.status()));
        filters.enterKeywords(unmatchedText());
        searchPage.search(results);
        Assert.assertTrue(results.isEmpty(), "The unmatched keyword should empty the list before reset");

        searchPage.reset(results);

        Assert.assertEquals(filters.getSelectedOption("Vacancy"), "-- Select --");
        Assert.assertEquals(filters.getSelectedOption("Status"), "-- Select --");
        Assert.assertEquals(filters.getCandidateName(), "");
        Assert.assertEquals(filters.getKeywords(), "");
        Assert.assertEquals(results.getTotalCount(), initialTotal,
                "Reset should restore the original record count");
        Assert.assertTrue(results.getCandidates().containsAll(initialCandidates),
                "Reset should restore the original visible candidate rows");
    }

    private Candidate requireCandidate(Predicate<Candidate> matches, String requirement) {
        return results.getCandidates().stream()
                .filter(matches)
                .findFirst()
                .orElseThrow(() -> new AssertionError("This scenario needs " + requirement
                        + " on the first page of Recruitment > Candidates. "
                        + "Run Maven with -DseedDemoData=true to prepare missing sample data."));
    }

    private String unmatchedText() {
        return "NoMatch" + UUID.randomUUID().toString().substring(0, 12);
    }
}
