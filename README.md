# Java Web Automation Framework

[![Web Automation Tests](https://github.com/Robert12222/Java-Web-Automation-Framework/actions/workflows/web-tests.yml/badge.svg?branch=main)](https://github.com/Robert12222/Java-Web-Automation-Framework/actions/workflows/web-tests.yml)
[![Cucumber BDD Tests](https://github.com/Robert12222/Java-Web-Automation-Framework/actions/workflows/cucumber-tests.yml/badge.svg?branch=main)](https://github.com/Robert12222/Java-Web-Automation-Framework/actions/workflows/cucumber-tests.yml)
![Cucumber](https://img.shields.io/badge/Cucumber-7.20.1-green)
![BDD](https://img.shields.io/badge/BDD_Scenarios-20-brightgreen)
![Java](https://img.shields.io/badge/Java-25-orange)
![Selenium](https://img.shields.io/badge/Selenium-4.54.0-green)
![TestNG](https://img.shields.io/badge/TestNG-7.10.2-red)
![Maven](https://img.shields.io/badge/Maven-Build-blue)
![Tests](https://img.shields.io/badge/Regression_Tests-46-brightgreen)
![Browsers](https://img.shields.io/badge/Browsers-4-blue)
![Cross Browser](https://img.shields.io/badge/Verified_Cross_Browser_Executions-184-brightgreen)

## Overview

A Java-based web automation testing framework developed from scratch using Selenium WebDriver, TestNG, Cucumber and Maven.

The framework automates functional, regression, smoke and end-to-end testing of the SauceDemo e-commerce application.

It demonstrates scalable automation architecture, object-oriented programming, thread-safe parallel execution, cross-browser compatibility, automated failure diagnostics, performance optimisation and continuous integration using GitHub Actions.

**Application under test:** <https://www.saucedemo.com/>

## Key Features

- Page Object Model (POM) architecture
- Object-oriented programming principles
- Reusable browser interaction methods
- Configurable WebDriver factory
- ThreadLocal WebDriver management
- Independent browser sessions for each test
- Data-driven testing using TestNG DataProviders
- Positive and negative functional testing
- Smoke, regression and end-to-end test groups
- Configurable parallel test execution
- Simultaneous cross-browser execution
- Chrome, Firefox, Microsoft Edge and Brave support
- Headed and headless browser execution
- Explicit waits and synchronisation
- Bounded recovery for navigation menu synchronisation
- Structured logging using SLF4J
- ExtentReports HTML reporting
- Automated failure screenshots
- HTML page-source capture
- Browser and session diagnostics
- Exception and stack-trace reporting
- GitHub Actions continuous integration
- Parallel browser matrix execution
- Automated CI artifact collection
- Windows and Linux browser support

## Technology Stack

| Technology | Version / Purpose |
| --- | --- |
| Java | Java 25 runtime, Java 17 compilation target |
| Selenium WebDriver | 4.54.0 |
| TestNG | 7.10.2 |
| Cucumber JVM | 7.20.1 |
| Maven | Dependency management and execution |
| Maven Compiler Plugin | 3.14.1 |
| Maven Surefire Plugin | 3.5.4 |
| ExtentReports | 5.1.2 |
| SLF4J | 1.7.36 |
| GitHub Actions | Continuous integration |
| Git | Version control |
| VS Code | Development environment |
| Windows 11 | Local execution |
| Ubuntu Linux | CI execution |

## Framework Architecture

```mermaid
flowchart TD
    A[Maven / TestNG / GitHub Actions] --> B[Test Classes]
    B --> C[Page Objects]
    B --> D[BaseTest]
    C --> E[BasePage]
    D --> F[BrowserConfig]
    D --> G[ThreadLocal WebDriver]
    F --> H[DriverFactory]
    H --> G
    H --> I[Chrome]
    H --> J[Firefox]
    H --> K[Microsoft Edge]
    H --> L[Brave]
    B -. TestNG Events .-> M[TestListener]
    M --> N[ExtentReports]
    M --> O[Screenshots]
    M --> P[Page Source]
    M --> Q[Session Diagnostics]
```

### Design Principles

The framework separates test logic, page interactions, browser configuration, reporting and diagnostics into independent components.

- **Page Object Model:** Encapsulates page locators and application-specific interactions.
- **Encapsulation:** Keeps implementation details within their respective classes.
- **Inheritance:** Shares reusable functionality through BasePage and BaseTest.
- **Abstraction:** Provides reusable browser interaction methods.
- **Polymorphism:** Uses the WebDriver interface across different browser implementations.
- **Factory pattern:** Centralises browser creation within DriverFactory.
- **Thread isolation:** Uses ThreadLocal to prevent WebDriver instances from being shared between execution threads.

## Project Structure

```text
Java-Web-Automation-Framework/
|
|-- .github/
|   `-- workflows/
|       |-- web-tests.yml
|       `-- cucumber-tests.yml
|
|-- src/
|   |-- main/
|   |   `-- java/
|   |       |-- drivers/
|   |       |   `-- DriverFactory.java
|   |       `-- pages/
|   |           |-- BasePage.java
|   |           |-- LoginPage.java
|   |           |-- InventoryPage.java
|   |           |-- CartPage.java
|   |           |-- CheckoutPage.java
|   |           `-- SessionPage.java
|   |
|   `-- test/
|       |-- java/
|       |   |-- hooks/
|       |   |   `-- CucumberHooks.java
|       |   |-- runners/
|       |   |   `-- CucumberTestRunner.java
|       |   |-- stepdefinitions/
|       |   |   |-- LoginSteps.java
|       |   |   |-- InventorySteps.java
|       |   |   |-- CartSteps.java
|       |   |   |-- CheckoutSteps.java
|       |   |   `-- SessionSteps.java
|       |   |-- listeners/
|       |   |   `-- TestListener.java
|       |   |-- tests/
|       |   |   |-- BaseTest.java
|       |   |   |-- LoginTest.java
|       |   |   |-- InventoryTest.java
|       |   |   |-- CartTest.java
|       |   |   |-- CheckoutTest.java
|       |   |   `-- SessionTest.java
|       |   `-- utils/
|       |       |-- BrowserConfig.java
|       |       |-- DiagnosticsUtils.java
|       |       |-- ExtentReportManager.java
|       |       `-- ScreenshotUtils.java
|       `-- resources/
|           |-- features/
|           |   |-- login.feature
|           |   |-- inventory.feature
|           |   |-- cart.feature
|           |   |-- checkout.feature
|           |   |-- session.feature
|           |   `-- purchase.feature
|           `-- simplelogger.properties
|
|-- pom.xml
|-- testng-cross-browser.xml
|-- .gitignore
`-- README.md
```

## Test Coverage

The framework contains 46 conventional TestNG regression test executions, including data-driven invocations, and 20 Cucumber scenario executions. The suites overlap in functional coverage.

| Functional Area | Coverage |
| --- | --- |
| Authentication | Successful login, invalid credentials, empty fields and locked-out users |
| Product inventory | Product visibility, product count, names, prices and product details |
| Product sorting | Alphabetical and price-based sorting |
| Shopping cart | Adding products, removing products, cart contents and navigation |
| Checkout | Customer information, product details, quantities, subtotal, tax and total |
| Session management | Logout, reauthentication, protected pages, refresh and browser history |
| End-to-end | Complete customer purchase journey |

### Test Groups

| Group | Per Browser | Across Four Browsers |
| --- | ---: | ---: |
| Smoke | 9 | 36 |
| Regression | 46 | 184 |
| End-to-end | 1 | 4 |

Test groups overlap. Smoke and end-to-end tests are included within the regression coverage and are not additional unique tests.

## Browser Compatibility

| Browser | Local Execution | Headless Execution | GitHub Actions |
| --- | --- | --- | --- |
| Google Chrome | Supported | Supported | Verified |
| Mozilla Firefox | Supported | Supported | Verified |
| Microsoft Edge | Supported | Supported | Verified |
| Brave | Supported | Supported | Verified |

Brave uses ChromeDriver with a custom browser executable.

Browser discovery supports Windows and Linux environments.

## Prerequisites

- Java JDK 25 recommended
- Apache Maven
- Git
- At least one supported browser installed
- Internet connectivity to access SauceDemo and resolve dependencies

Verify the local environment:

```bash
java -version
mvn -version
git --version
```

## Installation

Clone the repository:

```bash
git clone https://github.com/Robert12222/Java-Web-Automation-Framework.git
cd Java-Web-Automation-Framework
```

Download dependencies and compile the project:

```bash
mvn clean test-compile
```

## Running Tests

The following commands are compatible with PowerShell.

### Default Execution

```powershell
mvn clean test
```

Default configuration:

- Browser: Chrome
- Headless: false
- Parallel mode: methods
- Thread count: 4

### Headless Chrome

```powershell
mvn clean test "-Dbrowser=chrome" "-Dheadless=true"
```

### Headless Firefox

```powershell
mvn clean test "-Dbrowser=firefox" "-Dheadless=true"
```

### Headless Microsoft Edge

```powershell
mvn clean test "-Dbrowser=edge" "-Dheadless=true"
```

### Headless Brave

```powershell
mvn clean test "-Dbrowser=brave" "-Dheadless=true"
```

### Sequential Execution

```powershell
mvn clean test "-Dbrowser=chrome" "-Dheadless=true" "-DthreadCount=1"
```

### Parallel Execution

```powershell
mvn clean test "-Dbrowser=chrome" "-Dheadless=true" "-Dparallel=methods" "-DthreadCount=4"
```

### Smoke Tests

```powershell
mvn clean test "-Dgroups=smoke" "-Dheadless=true"
```

### Regression Tests

```powershell
mvn clean test "-Dgroups=regression" "-Dheadless=true"
```

### End-to-End Tests

```powershell
mvn clean test "-Dgroups=e2e" "-Dheadless=true"
```

### Execute a Specific Test Class

```powershell
mvn clean test "-Dtest=LoginTest" "-Dheadless=true"
```

### Execute a Specific Test Method

```powershell
mvn clean test "-Dtest=LoginTest#testSuccessfulLogin" "-Dheadless=true"
```

## Simultaneous Cross-Browser Execution

The Maven cross-browser profile uses a dedicated TestNG XML suite.

```powershell
mvn clean test "-Pcross-browser" "-Dheadless=true"
```

The suite executes all five functional test classes across four browsers.

```mermaid
flowchart TD
    A[TestNG Cross-Browser Suite] --> B[Chrome]
    A --> C[Firefox]
    A --> D[Microsoft Edge]
    A --> E[Brave]
    B --> F[46 Tests]
    C --> G[46 Tests]
    D --> H[46 Tests]
    E --> I[46 Tests]
    F --> J[Combined ExtentReport]
    G --> J
    H --> J
    I --> J
```

The XML suite uses test-level parallelism with four configured threads, while standard Maven execution uses configurable method-level parallelism.

### Verified Local Cross-Browser Results

| Browser | Passed | Failed |
| --- | ---: | ---: |
| Chrome | 46 | 0 |
| Firefox | 46 | 0 |
| Microsoft Edge | 46 | 0 |
| Brave | 46 | 0 |
| Total | 184 | 0 |

- Pass rate: 100%
- Skipped tests: 0
- Maven execution time: 3 minutes 57 seconds

## Parallel Execution and Thread Safety

Each test receives an independent WebDriver session.

ThreadLocal WebDriver management ensures that parallel test threads do not share browser sessions.

The test lifecycle:

1. Resolve the requested browser configuration.
2. Create an independent WebDriver instance.
3. Assign the instance to the current thread.
4. Execute the test using its own page objects.
5. Capture failure evidence when applicable.
6. Close the browser session.
7. Remove the WebDriver reference from ThreadLocal.

This approach reduces shared-state conflicts and supports independent parallel execution.

## Performance Benchmarking

Performance benchmarks were conducted using headless Chrome on Windows 11.

Each configuration executed the same 46-test regression suite.

| Threads | Suite Duration | Time Reduction | Speedup | Result |
| ---: | ---: | ---: | ---: | --- |
| 1 | 66.68s | Baseline | 1.00x | 46/46 passed |
| 2 | 45.02s | 32.48% | 1.48x | 46/46 passed |
| 4 | 37.00s | 44.51% | 1.80x | 46/46 passed |
| 6 | 36.31s | 45.55% | 1.84x | 46/46 passed |
| 8 | 44.68s | 32.99% | 1.49x | 46/46 passed |

```mermaid
xychart-beta
    title "Headless Chrome Regression Performance"
    x-axis "Threads" [1, 2, 4, 6, 8]
    y-axis "Suite Duration (Seconds)" 0 --> 80
    bar [66.68, 45.02, 37.00, 36.31, 44.68]
```

### Benchmark Findings

- 230 test executions completed successfully across five configurations.
- Six threads achieved the fastest observed execution time.
- Maximum observed execution time reduction was 45.55%.
- Four threads achieved a 44.51% reduction.
- Increasing concurrency to eight threads increased execution time.
- Four threads were retained as the default configuration because they achieved comparable performance to six threads with lower configured concurrency.

The benchmark uses TestNG suite duration rather than total Maven build time.

These results represent individual benchmark runs on a specific environment and do not establish a universally optimal thread count.

## Continuous Integration

GitHub Actions automatically executes the framework on Ubuntu Linux.

The conventional TestNG workflow supports:

- Push events targeting main
- Pull requests targeting main
- Manual workflow execution
- Maven dependency caching
- Java environment configuration
- Browser verification
- Browser-specific Linux configuration
- Brave browser installation
- Parallel browser matrix execution
- Headless regression testing
- Automated report and failure evidence uploads

### CI Execution Architecture

```mermaid
flowchart TD
    A[Push / Pull Request / Manual Trigger] --> B[GitHub Actions]
    B --> C[Chrome Runner]
    B --> D[Firefox Runner]
    B --> E[Edge Runner]
    B --> F[Brave Runner]
    C --> G[Regression Tests - 2 Threads]
    D --> H[Regression Tests - 2 Threads]
    E --> I[Regression Tests - 2 Threads]
    F --> J[Regression Tests - 2 Threads]
    G --> K[Browser-Specific Artifacts]
    H --> K
    I --> K
    J --> K
```

Each browser runs in an independent GitHub Actions job using two configured test execution threads.

Matrix fail-fast is disabled so that a failure in one browser does not prevent the remaining browser jobs from completing.

### Verified CI Results

Successful four-browser workflow run #9:

| Browser | Job Duration | Result |
| --- | ---: | --- |
| Chrome | 1m 03s | Passed |
| Firefox | 2m 33s | Passed |
| Microsoft Edge | 1m 46s | Passed |
| Brave | 2m 08s | Passed |

- Overall workflow duration: 2m 37s
- Successful jobs: 4/4
- Generated artifacts: 8

The four-browser workflow was successfully executed again in run #10 and after BDD integration in runs #14 (pull request) and #15 (main). See Cucumber Cross-Browser CI for the combined results.

CI job durations include environment setup, dependency handling, browser preparation, test execution and artifact uploads.

They should not be directly compared with local TestNG suite durations.

## Reporting

The conventional TestNG suite uses ExtentReports to generate an interactive HTML report containing:

- Test execution status
- Pass, fail and skip statistics
- Test execution duration
- Browser categorisation
- Test group categorisation
- Execution logs
- Failure exceptions
- Embedded failure screenshots
- Links to additional diagnostic evidence

The report is generated at:

```text
target/reports/ExtentReport.html
```

Open the report on Windows:

```powershell
Start-Process target/reports/ExtentReport.html
```

## Automated Failure Diagnostics

When a test fails, the framework captures diagnostic evidence before the browser session is closed.

| Evidence | Purpose |
| --- | --- |
| Screenshot | Visual application state at failure |
| HTML page source | DOM and element investigation |
| Diagnostics file | Browser, environment and session information |
| Exception details | Failure message and stack trace |
| ExtentReport | Test result and consolidated evidence |
| Surefire results | Maven and TestNG execution results |

Generated files are stored in:

```text
target/
|-- reports/
|-- screenshots/
|-- diagnostics/
`-- surefire-reports/
```

Unique filenames include browser information, timestamps and identifiers to reduce collisions during parallel execution.

### CI Failure Validation

The failure-handling mechanism was validated using a dedicated test branch containing an intentionally incorrect assertion.

The workflow executed across all four browsers and returned the expected failure status.

GitHub Actions workflow run #11 generated 12 artifacts:

- Four ExtentReports artifacts
- Four Surefire results artifacts
- Four failure evidence artifacts

This demonstrated that reporting and evidence collection remained operational when tests failed in CI.

The intentional failure was isolated from the main branch.

## CI Artifacts

Successful browser jobs upload:

```text
<browser>-extent-report
<browser>-surefire-results
```

Failed browser jobs also attempt to upload:

```text
<browser>-failure-evidence
```

Artifacts are retained for 14 days.

To access reports:

1. Open the repository's Actions tab.
2. Select a workflow execution.
3. Navigate to the Artifacts section.
4. Download the relevant browser artifact.
5. Extract the archive and open the report.

Failures occurring before test execution may not produce test-level diagnostic files.

## Technical Challenges and Solutions

### 1. Parallel WebDriver Isolation

**Challenge:** Shared WebDriver references can introduce conflicts when multiple tests execute concurrently.

**Solution:** Implemented ThreadLocal WebDriver management with independent browser sessions and reliable cleanup.

### 2. Stale Element Synchronisation

**Challenge:** A cart navigation test encountered a StaleElementReferenceException during parallel execution.

**Solution:** Improved page synchronisation and inventory readiness checks to account for dynamic DOM changes.

### 3. Navigation Menu Stability

**Challenge:** Logout-related tests encountered navigation menu timeouts under higher parallel execution loads.

**Solution:** Added explicit menu readiness checks and bounded retry logic for opening the navigation menu.

Subsequent regression executions completed successfully.

### 4. Microsoft Edge Linux Sandbox Failure

**Challenge:** Microsoft Edge failed to launch on the GitHub Actions Linux runner because its SUID sandbox helper had incorrect ownership or permissions.

The initial startup diagnostic terminated with exit code 134.

**Solution:** Corrected sandbox ownership and permissions within the Edge-specific CI job:

```bash
sudo chown root:root /opt/microsoft/msedge/msedge-sandbox
sudo chmod 4755 /opt/microsoft/msedge/msedge-sandbox
```

A subsequent standalone browser startup diagnostic timed out with exit code 124.

The standalone diagnostic was removed, allowing Selenium to manage browser startup directly after the sandbox permission correction.

The Chrome, Firefox and Edge CI matrix subsequently completed successfully.

### 5. Brave Cross-Platform Compatibility

**Challenge:** Brave required custom executable discovery and installation within the Linux CI environment.

**Solution:** Implemented portable browser discovery and added a browser-specific Brave installation step to GitHub Actions.

The complete four-browser matrix subsequently passed.

### 6. GitHub Actions Runtime Deprecation

**Challenge:** Older GitHub Actions dependencies produced Node.js runtime deprecation warnings.

**Solution:** Updated the workflow dependencies to:

- actions/checkout@v5
- actions/setup-java@v5
- actions/upload-artifact@v6

### 7. Parallel Performance Optimisation

**Challenge:** Increasing thread count did not consistently improve execution speed.

**Solution:** Benchmarked five concurrency configurations and retained four threads as the default local configuration based on observed performance.

### 8. Maven Central Rate Limiting

**Challenge:** Brave in pull request regression run #14 and Chrome in main regression run #15 encountered HTTP 429 (Too Many Requests) while resolving `maven-clean-plugin:3.2.0`. Both builds stopped before test execution.

**Resolution:** Re-ran only the failed jobs. Both retries succeeded without changes to Java code, dependencies or workflow configuration. This distinguishes external dependency resolution failures from application or automation defects. Recurrence remains possible; no permanent retry mechanism was added.

## Version Control

The repository excludes generated build output, local benchmark logs and diagnostic evidence from version control.

GitHub Actions provides downloadable execution artifacts without requiring generated reports to be committed to the repository.

## Behaviour-Driven Development (BDD)

The Cucumber suite complements the conventional TestNG suite by expressing business behaviours in Gherkin. Both suites reuse the existing Selenium page objects and browser factory. BDD encourages collaboration around concrete examples of expected behaviour.

### BDD Architecture

```mermaid
flowchart TD
    A[Gherkin feature files] --> B[Cucumber TestNG runner]
    B --> C[Step definitions]
    B --> D[Cucumber hooks]
    C --> E[Existing page objects]
    D --> F[ThreadLocal WebDriver]
    F --> G[DriverFactory]
    E --> F
    B --> H[HTML and JSON reports]
    D --> H
```

Feature files describe behaviour; step definitions translate steps into Java calls. Page objects encapsulate Selenium interactions. Hooks manage scenario setup, failure evidence and teardown. Glue identifies the packages containing hooks and step definitions.

### BDD Coverage

| Feature | Scenario executions |
| --- | ---: |
| Authentication | 5 |
| Inventory | 3 |
| Shopping cart | 4 |
| Checkout | 4 |
| Session management | 2 |
| End-to-end purchase | 2 |
| Total | 20 |

The latest local Chrome run passed all 20 scenarios with zero failures, errors or skips. The original 46-test TestNG suite also passed after Cucumber integration. The combined 66 executions include overlapping business behaviours, rather than 66 distinct requirements.

### Gherkin and Reusable Steps

```gherkin
@smoke
Scenario: View available products
  Given the user is on the login page
  When the user logs in with username "standard_user" and password "secret_sauce"
  Then the products page should be displayed
  And 6 products should be displayed
```

The example uses public SauceDemo demonstration credentials, not production secrets. The actual inventory feature shares its login steps through a Background.

- Given establishes preconditions; When describes an action; Then verifies an outcome.
- Background runs common steps before each scenario in a feature.
- Scenario Outline and Examples repeat a scenario for each example row.
- Data Tables pass structured values into a single step, such as a list of products to add to the cart.
- Cucumber expressions such as `{string}` and `{int}` allow reusable parameterised steps.
- Tags select scenarios without changing Java code.

### Running Cucumber

The `cucumber` Maven profile selects the Cucumber runner independently of the standard TestNG suite. Do not combine it with the conventional `cross-browser` profile.

```powershell
mvn clean test -Pcucumber "-Dbrowser=chrome" "-Dheadless=true"
```

Validate step bindings without executing browser steps:

```powershell
mvn test -Pcucumber "-Dcucumber.execution.dry-run=true"
```

Run selected scenarios:

```powershell
mvn clean test -Pcucumber "-Dheadless=true" "-Dcucumber.filter.tags=@smoke"
mvn clean test -Pcucumber "-Dheadless=true" "-Dcucumber.filter.tags=@e2e"
mvn clean test -Pcucumber "-Dheadless=true" "-Dcucumber.filter.tags=@login or @cart"
mvn clean test -Pcucumber "-Dheadless=true" "-Dcucumber.filter.tags=@regression and not @smoke"
```

The combined login/cart selection returned nine passing scenarios, assuming the recorded command order. The inventory/smoke intersection was verified by the controlled failure test.

### Parallel Scenario Execution

The runner extends `AbstractTestNGCucumberTests` and overrides its scenario DataProvider:

```java
@Override
@DataProvider(parallel = true)
public Object[][] scenarios() {
    return super.scenarios();
}
```

Surefire passes the Maven `threadCount` property to TestNG's `dataproviderthreadcount` setting. Each scenario uses an isolated browser session managed through hooks and ThreadLocal storage.

```powershell
mvn clean test -Pcucumber "-Dbrowser=chrome" "-Dheadless=true" "-DthreadCount=4"
```

### Cucumber Performance Benchmark

Headless Chrome on Windows 11, with the same 20 scenarios per run:

| Threads | Suite duration | Maven duration | Result |
| ---: | ---: | ---: | --- |
| 1 | 40.71s | 44.868s | 20/20 passed |
| 2 | 27.82s | 32.615s | 20/20 passed |
| 4 | 20.90s | 26.491s | 20/20 passed |
| 6 | 20.98s | 25.847s | 20/20 passed |
| 8 | 22.65s | 27.387s | 20/20 passed |

The thread assignments for the four later runs follow the recorded command order. Across the five runs, 100 scenario executions passed. Four threads achieved a 48.66% suite-time reduction (1.95x speedup) against the one-thread baseline. Six threads had the lowest total Maven time. Four threads remain the local default; a subsequent four-thread run passed in 20.91 seconds. These are preliminary measurements, not a statistically established optimum.

### Cucumber Reports and Failure Evidence

Reports are generated at:

```text
target/cucumber-reports/cucumber.html
target/cucumber-reports/cucumber.json
target/surefire-reports/
```

Open the HTML report on Windows:

```powershell
Invoke-Item target/cucumber-reports/cucumber.html
```

A controlled failure changed the expected inventory count from six to 99. The report displayed the failed Gherkin step, expected and actual values, Java stack trace and an embedded screenshot of the inventory page. The correct assertion was restored and all 20 scenarios subsequently passed. Cucumber screenshot reporting is separate from the conventional TestNG ExtentReports diagnostics.

### Cucumber Cross-Browser CI

The separate `cucumber-tests.yml` workflow is configured for Chrome, Firefox, Edge and Brave on Ubuntu, using two scenario worker threads per browser job. It supports push and pull request events targeting main and manual dispatch. It validates step definitions using dry-run mode before running scenarios and uploads HTML/JSON and Surefire artifacts even on test failure, when available.

| Suite | Per browser | Four-browser target |
| --- | ---: | ---: |
| Conventional TestNG | 46 | 184 |
| Cucumber BDD | 20 | 80 |
| Combined | 66 | 264 |

Both four-browser workflows passed on pull request #1 and on the merged main branch (commit `705a173`).

| Browser | TestNG regression | Cucumber BDD |
| --- | --- | --- |
| Chrome | Passed | Passed |
| Firefox | Passed | Passed |
| Microsoft Edge | Passed | Passed |
| Brave | Passed | Passed |

| Main branch workflow | Run | Successful jobs | Artifacts | Duration |
| --- | --- | ---: | ---: | --- |
| Web Automation Tests | #15 (attempt 2) | 4/4 | 8 | 1m 1s (retry attempt) |
| Cucumber BDD Tests | #2 | 4/4 | 8 | 2m 6s |
| Combined | | 8/8 | 16 | |

The pull request Cucumber workflow (#1) completed in 1m 45s with four successful jobs and eight artifacts. All eight pull request checks passed after retrying the transient Maven dependency failure.

The expected combined CI coverage is 264 executions across four browsers. Workflow success is verified; individual CI test counts have not been independently audited. The local conventional cross-browser run separately verified 184 passing executions.

Cucumber artifacts are named `<browser>-cucumber-reports` and `<browser>-cucumber-surefire-results`, with 14-day retention. Local `mvn clean` replaces previous generated reports.

## Future Enhancements

- Externalised test data using JSON or CSV
- Additional negative and boundary-value scenarios
- API automation and UI/API integration testing
- Selenium Grid and remote browser execution
- Docker-based execution environments
- Additional operating system coverage
- Accessibility testing
- Visual regression testing
- Scheduled regression execution
- Historical test result tracking
- Repeated performance benchmarks with median execution times

## Author

Robert James

Software QA Engineer | Test Automation Engineer

GitHub: <https://github.com/Robert12222>

## Related Projects

Python Appium Mobile Automation Framework:

<https://github.com/Robert12222/mobile-automation-framework>

Java REST Assured API Automation Framework:

<https://github.com/Robert12222/Java-API-Automation-Framework>
