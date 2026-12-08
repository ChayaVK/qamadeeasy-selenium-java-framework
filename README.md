# QAMadeEasy Selenium Framework

A Selenium + Java + TestNG test framework for the **QAMadeEasy Shop**, built step by step in *Selenium with Java, Part 4*, with Cucumber BDD scenarios added in *Part 6*.

## What's inside

| Area | Tools |
| --- | --- |
| Browser automation | Selenium 4 (Chrome, Firefox, Edge; local or Selenium Grid) |
| Test runner | TestNG (groups, DataProviders, listeners, parallel runs, retries) |
| BDD | Cucumber 7 feature files in `src/test/resources/features`, step definitions in `src/test/java/com/qamadeeasy/bdd`, run by TestNG |
| Design | Page Object Model with fluent page methods and a header component |
| Settings | `config.properties` + environment files (`qa`, `staging`, `docker`), overridable with `-D` options or environment variables |
| Test data | JSON (Jackson), Excel (Apache POI), unique users created through the API |
| API | REST Assured: resets data, creates users, fills carts, checks invoices |
| Reports | Extent Reports (with screenshots), Allure, TestNG reports, Log4j2 log file |
| CI/CD | GitHub Actions (smoke on every push, nightly cross-browser regression, Grid in Docker, Cucumber scenarios) |

## Run it

1. Start the shop: `cd qamadeeasy-shop` then `npm start` (keep the window open).
2. In another terminal, from this folder:

| Command | Runs |
| --- | --- |
| `mvn clean test` | the full regression suite in Chrome |
| `mvn clean test -Dsuite=suites/smoke.xml` | only the smoke tests |
| `mvn clean test -Dbrowser=firefox` | the suite in Firefox |
| `mvn clean test -Dheadless=true` | without a browser window |
| `mvn clean test -Denv=staging` | against the staging settings |
| `mvn clean test -Dsuite=suites/cucumber.xml` | all Cucumber scenarios |
| `mvn clean test -Dsuite=suites/cucumber.xml "-Dcucumber.filter.tags=@smoke"` | Cucumber scenarios with a tag |
| `mvn test -Dsuite=suites/cucumber-rerun.xml` | only the Cucumber scenarios that failed last time |
| `docker compose up --build --abort-on-container-exit --exit-code-from tests` | everything in Docker, on Selenium Grid |

## Reports

- Extent: `target/reports/extent-report.html`
- Allure: `npx allure-commandline generate target/allure-results -o target/allure-report --clean`, then open `target/allure-report/index.html` (or run `npx allure-commandline serve target/allure-results`)
- Cucumber: `target/cucumber/report.html`
- Logs: `target/logs/test-run.log`
- Screenshots of failures: `target/reports/screenshots`
