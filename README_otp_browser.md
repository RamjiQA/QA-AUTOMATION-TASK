# HelloBooks Selenium Automation - OTP & Cross-Browser

## OTP Automation (Mailinator)
- Each signup test generates a unique email: `qa.automation<timestamp>@mailinator.com`.
- After submitting the signup form, the test fetches the OTP from Mailinator public inbox via API.
- The OTP is entered automatically in the UI to complete verification.
- No manual intervention is needed for OTP.
- If the OTP UI changes, update selectors in `SignupTest.java`.

## Cross-Browser Support
- Supported browsers: Chrome, Firefox, Edge.
- Set the browser in `.env`:
  - `BROWSER=chrome` (default)
  - `BROWSER=firefox`
  - `BROWSER=edge`
- Set `HEADLESS=true` for headless mode.
- All tests will run on the selected browser.

## Prerequisites
- Java 17+, Maven
- Chrome, Firefox, and/or Edge installed

## How to Run
1. Copy `.env.example` to `.env` and set your desired browser and options.
2. Run all tests:
   ```
mvn test
   ```
3. Run a specific test:
   ```
mvn -Dtest=SignupTest test
   ```

## Troubleshooting
- If OTP is not found, check Mailinator inbox for delays or spam filtering.
- If browser is not launching, ensure the browser is installed and WebDriverManager can download the driver.

## Extending
- To add more browsers, extend the `setUp()` method in test classes.
- For private inboxes or more robust OTP, use MailSlurp or Mailinator API key.

---
Automation is now fully CI-ready, robust, and covers OTP and browser matrix requirements.
