# Candidate Search Project Report

## Objective

Verify that an OrangeHRM recruiter can locate candidates by name, narrow results by vacancy or application status, and recover the original list after an empty search.

## Application and tools

The application under test is the [OrangeHRM public demo](https://opensource-demo.orangehrmlive.com/). The framework uses Java 17, Selenium WebDriver 4.27.0, TestNG 7.10.2, WebDriverManager 5.9.2, and ExtentReports 5.1.2. Maven Surefire runs the suite configured in `testng.xml`.

## Implementation

| Component | Responsibility |
| --- | --- |
| `CandidateSearchPage` | Opens the Candidates screen and submits or resets the search form. |
| `CandidateFilterPage` | Handles name autocomplete, keywords, Vacancy and Status dropdowns, and the inline name validation message. |
| `CandidateResultPage` | Waits for the table to refresh and reads the record count, empty state, and candidate rows. |
| `CandidateSearchTest` | Defines the test scenarios and asserts that the results match the requested search or filter. |
| `BaseTest`, `LoginPage`, and `NavigationBar` | Share the reference project's setup, demo sign-in, and navigation. |
| `DriverFactory` and `ExtentManager` | Manage Chrome WebDriver and write the HTML report with failure screenshots. |

## Test data and synchronization

Each test starts on a fresh Candidates screen. The positive tests obtain expected names and filter values from the unfiltered table. With `-DseedDemoData=true`, the setup supplies a synthetic candidate with an active vacancy and an application status when the first results page lacks one. The search assertions still exercise the browser UI. The negative scenarios generate unique text for a candidate name or keyword. Explicit waits synchronize autocomplete, dropdowns, and result rendering.

## Evidence

The [test cases](test-cases.md) describe the expected outcomes. Running the suite generates `reports/ExtentReport.html` and the Surefire results under `target/surefire-reports/`. The live demo is shared, so the exact candidate names and counts can vary between runs.
