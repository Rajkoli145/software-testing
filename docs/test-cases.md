# Candidate Search Test Cases

**Preconditions.** The demo admin can sign in. The positive name and filter scenarios read candidate data from the first results page. Run with `-DseedDemoData=true` to supply a synthetic candidate linked to an active vacancy if suitable data is missing. On a read-only run, a missing prerequisite causes the affected test to fail with a setup message.

| ID | Scenario | Steps | Expected result |
| --- | --- | --- | --- |
| TC01 | Load Candidates | Open Recruitment and navigate to Candidates. | The search form is visible and the result count agrees with the presence of candidate rows. |
| TC02 | Search by candidate name | Type a listed candidate's name, select the matching autocomplete suggestion, and click Search. | The table contains one record matching the selected candidate. |
| TC03 | Filter by Vacancy or Status | For each TestNG DataProvider input, select the corresponding value from a displayed candidate and click Search. | All displayed results match the selected filter, including the sample candidate. |
| TC04 | Combine Vacancy and Status | Select both values from a displayed candidate and click Search. | All displayed results match both values, including the sample candidate. |
| TC05 | Search with an unmatched keyword | Enter a unique keyword and click Search. | The summary says No Records Found and the table has zero candidate rows. |
| TC06 | Submit an unknown candidate name | Enter a unique name, wait for the empty suggestion list, and click Search. | The name shows an Invalid message and the record count stays the same. |
| TC07 | Reset the search | Enter an unmatched keyword and set Name, Vacancy, and Status where suitable data is available. Submit to get empty results, then click Reset. | The text inputs clear, both dropdowns return to their defaults, and the unfiltered list returns. |

Seven test methods produce eight TestNG invocations because TC03 runs for both Vacancy and Status.
