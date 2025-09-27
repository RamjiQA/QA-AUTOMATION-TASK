# HelloBooks Selenium Automation

This project is a sample Selenium UI automation suite for HelloBooks (https://dev.hellobooks.ai/) using Java, TestNG, and the Page Object Model.

## Prerequisites
- Java 11 or higher
- Maven 3.6+
- Chrome browser

## Setup
1. Clone/download this project.
2. Open a terminal in the project root.
3. Run `mvn clean install` to download dependencies and build the project.

## Running Tests
- To run all tests:
  ```
  mvn test
  ```
- Test results and reports will be available in the `target/surefire-reports` directory.

## Project Structure
- `src/main/java/com/hellobooks/pages/` — Page Object classes
- `src/test/java/com/hellobooks/tests/` — Test classes
- `testng.xml` — TestNG suite configuration

## Configuration
- Update test user credentials in `LoginTest.java` before running tests.
- WebDriverManager automatically manages browser drivers.

## Notes
- Add more Page Objects and tests for Signup and Onboarding as needed.
- Use explicit waits (WebDriverWait) for stability.
- Extend reporting and add screenshots on failure for advanced use.
