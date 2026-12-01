# AI Core Playwright Setup

## AI Core
Make sure you have AI Core locally installed!

## Run Codegen
Use codegen to help write tests.
```
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="codegen http://localhost:9090/semoss-ui/packages/client/dist/#/"
```

## For testers using local SEMOSS setup
Remember to update environment to latest changes
```
git pull Monolith
git pull Semoss
```

```
git pull semoss-ui
pnpm install
pnpm run dev:client
```

## Running the tests
`./mvnw test` runs everything as four group suites in `aicore.suite` (catalogs, apps, platform, documentation), one after another, each in its own JVM so memory is released between groups. A new test package must be added to one of the `*GroupSuite` classes (`SourceHygieneTests` fails otherwise). `FullSuite` runs everything in one JVM, for the IDE. Useful options:
- One group: `-Dtest=aicore/suite/CatalogGroupSuite`
- One class or method: `-Dtest=aicore/unit/model/ModelViewLogsTests` or `-Dtest='aicore/unit/model/ModelViewLogsTests#testLogs' -Dsurefire.failIfNoSpecifiedTests=false`
- Sequential run (lower memory, no clashes on shared test zips): `-Djunit.jupiter.execution.parallel.enabled=false`
- Skip tests that need something your server doesn't have: `-DexcludedGroups=needsLlm,needsBiApp`
  - `needsLlm`: a working LLM behind the model catalog (model chat, playground responses)
  - `needsBiApp`: the legacy BI system app
- Documentation (screenshot) tests skip themselves when the server's version equals `current_version` (`.env.defaults`: `0.0.1-SNAPSHOT`, i.e. any dev build). To run them, set the `current_version` environment variable (not a `-D` property) to something else, e.g. `current_version=docs-no-skip`.

On a fresh server, create the test users from the config (`NATIVE_USERNAME`, `AUTHOR_USERNAME`, ...) first; users that already exist are skipped:
```
./mvnw test-compile exec:java -Dexec.mainClass=aicore.base.TestUsersSetup -Dexec.classpathScope=test
```

Test setup and cleanup create and delete catalogs and apps through the API (`aicore.framework.SemossApi`) with the logged-in user's session; tests that exercise a feature still drive the UI.

## Writing tests
- **Page helpers** are static methods in `…Utils` classes (`src/main/java/aicore/**`), taking the `Page` first: `AppPageUtils.searchApp(page, name, "")`. There are no instance page objects; `SourceHygieneTests` fails on new classes in `aicore/pages` that don't end in `Utils`.
- **Preconditions through the API, the feature under test through the UI.** Create catalogs with `CatalogSetupUtils.uploadCatalogZip`, delete with `CommonUtils.deleteCatalogForCleanup` / `deleteAppForCleanup` in teardown (these log instead of failing, so a cleanup problem never hides the test's own result). Use `SemossApi.runPixel` for other setup.
- **Checks retry.** Use Playwright assertions (`assertThat(locator).isVisible()/hasText(...)`) rather than reading `isVisible()` once. A helper that answers "is it there?" for both outcomes waits for something that proves the page section has rendered before checking.
- **No fixed sleeps.** Wait for the element, the response (`page.waitForResponse`) or the state you need. The few time-based waits left (poll intervals, drag steps, screenshot settling) carry a comment saying why; `SourceHygieneTests` fails on a `waitForTimeout`/`Thread.sleep` without one.
- **Independent tests.** Each test creates what it needs (unique names via `CommonUtils.getTimeStampName()` in instance fields, not static ones) and cleans up after itself; classes run in parallel and tests in any order.
- **Charts**: assert on the rendered data with `ChartDataUtils` instead of screenshots.

# Testing Tickets - Contributor's Guide

If you have recently implemented a new functionality or page that will require e2e testing, you can help the testing team by either emailing them an outline of the relevant Features and Scenarios or creating the Epic and Task tickets yourself here in the e2e repo using the guidelines below. 

## Constructs & GitHub Setup

At a high level, each **page** in the AI Core platform is referred to a **Feature** and represented as an **Epic** ticket.

Within each page, each piece of **functionality** is referred to as a **Scenario** and is represented as a **Task** ticket. These Scenario Task tickets are the **children/sub-issues** of their associated Epic ticket. 

Each scenario ticket then contains one test formatted usning the **Given, When, Then** template:

`Given [the preconditions(s) or current state], 
When [event or user action],
Then [expected outcome]`

For example, the Epic ticket for the **Member Settings page** feature contains sub-issues for **User List** and **Add Native Account**. The User List scenario then tests the functionality that **given** a user is logged in as an admin, **when** they go to the Member Settings page, **then** they can properly use the pagination to view all users in the table. 

Feel free to view the current Issues for more detailed examples!

## Outline Example https://github.com/SEMOSS/e2e/issues/41

### [EPIC ISSUE] Feature: Member Settings page
#### [TASK SUB-ISSUE] Scenario 1: User List
- **Given:** a user is logged in as admin
- **When:** they go to the Member Settings page
- **Then:** they can properly use the pagination 

#### [TASK SUB-ISSUE] Scenario 2: Add Native Account
- **Given:** ...
- **When:** ...
- **Then:** ...


### Run Trace Viewer
- To run Trace Viewer, please enable traces before running the test in config.properties or local.properties
- After running tests with use_trace set to true. Find the zip of the test you ran in traces/features directory
- Then from the e2e directory, run:

`mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="show-trace '/path/to/zip.zip'"`

- a Chromium browser should open where you can view the webpage and click through playwright commands, and view network calls

### Developer WIKI

+ [More in depth info, tips, and tricks can be found here](wiki/README.md)