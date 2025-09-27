# HelloBooks QA Automation Suite

A comprehensive UI automation testing suite for HelloBooks (https://dev.hellobooks.ai/) covering Login, Signup, and Onboarding flows using Java, Selenium, TestNG, and the Page Object Model.

## 🎯 Project Overview

This automation suite provides comprehensive testing coverage for:
- **Login Flow**: Valid/invalid login, field validations, security checks
- **Signup/Onboarding Flow**: User registration, OTP verification, form validations
- **Security Testing**: XSS prevention, input validation, password security
- **Cross-browser Testing**: Chrome, Firefox, Edge support

## 📋 Test Coverage

### Test Cases (35+ Test Cases)
- **Login Tests**: 12 test cases covering valid/invalid login, field validations, security
- **Signup Tests**: 15 test cases covering registration flow, validations, OTP handling
- **Security Tests**: 8 test cases covering XSS, SQL injection, input validation
- **Onboarding Tests**: 5 test cases covering organization setup and validations

### Priority Distribution
- **P1 (High Priority)**: 20 test cases - Critical functionality
- **P2 (Medium Priority)**: 12 test cases - Important features
- **P3 (Low Priority)**: 3 test cases - Nice-to-have features

## 🚀 Prerequisites

- **Java**: 11 or higher
- **Maven**: 3.6 or higher
- **Browsers**: Chrome (default), Firefox, Edge
- **Memory**: Minimum 4GB RAM recommended
- **Network**: Internet connection for OTP handling

## ⚙️ Setup Instructions

### 1. Clone and Setup
```bash
# Clone the repository
git clone <repository-url>
cd selenium

# Copy environment configuration
cp env.example .env

# Edit .env file with your configuration
nano .env
```

### 2. Install Dependencies
```bash
# Install Maven dependencies
mvn clean install

# Verify installation
mvn -version
java -version
```

### 3. Configuration

#### Environment Variables (.env file)
```bash
# Application Configuration
BASE_URL=https://dev.hellobooks.ai
BROWSER=chrome
HEADLESS=false

# Test Data
TEST_EMAIL_PREFIX=qa.automation
TEST_EMAIL_DOMAIN=mailinator.com
TEST_PASSWORD=Sample@123

# OTP Handling
OTP_MODE=mailinator  # Options: mailinator, manual, mock

# Reporting
SCREENSHOT_PATH=screenshots
REPORT_PATH=target/allure-results
```

#### OTP Handling Strategies

**Option 1: Mailinator Integration (Recommended)**
```bash
OTP_MODE=mailinator
```
- Automatically fetches OTP from Mailinator inbox
- Uses disposable email addresses
- Fully automated testing

**Option 2: Manual OTP Entry**
```bash
OTP_MODE=manual
MANUAL_OTP=123456
```
- Requires manual OTP entry during test execution
- Useful for debugging OTP flow

**Option 3: Mock OTP (Development)**
```bash
OTP_MODE=mock
```
- Bypasses OTP verification
- For development and debugging

## 🏃‍♂️ Running Tests

### Run All Tests
```bash
# Run complete test suite
mvn test

# Run with specific browser
BROWSER=firefox mvn test

# Run in headless mode
HEADLESS=true mvn test
```

### Run Specific Test Suites
```bash
# Run smoke tests only
mvn test -Dtest=LoginTest,SignupTest

# Run validation tests
mvn test -Dtest=*ValidationTest

# Run security tests
mvn test -Dtest=SecurityTest
```

### Run with TestNG XML
```bash
# Run specific test groups
mvn test -DsuiteXmlFile=testng.xml
```

### Parallel Execution
```bash
# Run tests in parallel (3 threads)
mvn test -Dparallel=methods -DthreadCount=3
```

## 📊 Test Reports

### Allure Reports (Recommended)
```bash
# Generate Allure report
mvn allure:report

# Serve Allure report
mvn allure:serve
```

### Surefire Reports
```bash
# View Surefire reports
open target/surefire-reports/index.html
```

### Screenshots
- Screenshots are automatically captured on test failures
- Location: `screenshots/` directory
- Naming: `{ClassName}_{MethodName}_{Timestamp}.png`

## 🏗️ Project Structure

```
selenium/
├── src/
│   ├── main/java/com/hellobooks/
│   │   ├── pages/                 # Page Object Model classes
│   │   │   ├── BasePage.java     # Base page with common functionality
│   │   │   ├── LoginPage.java    # Login page object
│   │   │   ├── SignupPage.java   # Signup page object
│   │   │   └── OnboardingPage.java
│   │   └── utils/                # Utility classes
│   │       ├── ConfigUtil.java   # Configuration management
│   │       ├── TestDataUtil.java # Test data generation
│   │       ├── MailinatorUtil.java # OTP handling
│   │       ├── ScreenshotUtil.java
│   │       └── ReportUtil.java   # Reporting utilities
│   └── test/java/com/hellobooks/tests/
│       ├── LoginTest.java        # Login flow tests
│       ├── LoginValidationTest.java
│       ├── SignupTest.java       # Signup flow tests
│       ├── SignupValidationTest.java
│       ├── SecurityTest.java     # Security tests
│       └── OnboardingTest.java
├── screenshots/                  # Test failure screenshots
├── target/allure-results/        # Allure report data
├── testng.xml                   # TestNG suite configuration
├── pom.xml                      # Maven configuration
├── .env                         # Environment variables
└── README.md                    # This file
```

## 🔧 Configuration Options

### Browser Configuration
```bash
# Chrome (default)
BROWSER=chrome

# Firefox
BROWSER=firefox

# Edge
BROWSER=edge
```

### Headless Mode
```bash
# Run in headless mode
HEADLESS=true
```

### Window Size
```bash
# Custom window size
WINDOW_SIZE=1920x1080
```

### Wait Timeouts
```bash
# Custom timeouts (seconds)
IMPLICIT_WAIT=10
EXPLICIT_WAIT=10
PAGE_LOAD_TIMEOUT=30
```

## 🛡️ Security Testing

The suite includes comprehensive security testing:

### XSS Prevention
- Tests script tag injection in form fields
- Validates input sanitization
- Checks for script execution

### SQL Injection Prevention
- Tests SQL injection payloads
- Validates error handling
- Ensures graceful failure

### Input Validation
- Tests extremely long inputs
- Validates field length limits
- Checks special character handling

### Password Security
- Validates password masking
- Tests password policy enforcement
- Checks clipboard copy prevention

## 🐛 Defect Management

### Defect Logging
- Template: `Defect_Log_Template.csv`
- Automatic defect detection
- Screenshot evidence capture
- Severity classification

### Known Issues
- See `Defect_Log_Template.csv` for current issues
- Regular updates with new findings
- Priority-based resolution

## 🔄 CI/CD Integration

### GitHub Actions (Example)
```yaml
name: HelloBooks Automation Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 11
        uses: actions/setup-java@v2
        with:
          java-version: '11'
      - name: Run tests
        run: mvn test
      - name: Generate report
        run: mvn allure:report
```

### Jenkins Pipeline
```groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }
        stage('Report') {
            steps {
                sh 'mvn allure:report'
                publishHTML([
                    allowMissing: false,
                    alwaysLinkToLastBuild: true,
                    keepAll: true,
                    reportDir: 'target/site/allure-maven-plugin',
                    reportFiles: 'index.html',
                    reportName: 'Allure Report'
                ])
            }
        }
    }
}
```

## 📈 Performance Considerations

### Parallel Execution
- Tests run in parallel by default
- Configurable thread count
- Optimized for CI/CD environments

### Resource Management
- Automatic WebDriver cleanup
- Memory optimization
- Screenshot compression

### Retry Strategy
- Configurable retry attempts
- Flaky test handling
- Smart wait strategies

## 🚨 Troubleshooting

### Common Issues

**1. WebDriver Issues**
```bash
# Clear WebDriver cache
mvn clean
rm -rf ~/.m2/repository/io/github/bonigarcia/webdrivermanager
```

**2. OTP Issues**
```bash
# Check Mailinator connectivity
curl -I https://www.mailinator.com

# Use manual OTP mode
OTP_MODE=manual MANUAL_OTP=123456 mvn test
```

**3. Memory Issues**
```bash
# Increase Maven memory
export MAVEN_OPTS="-Xmx2g -XX:MaxPermSize=512m"
mvn test
```

**4. Browser Issues**
```bash
# Run in headless mode
HEADLESS=true mvn test

# Use different browser
BROWSER=firefox mvn test
```

### Debug Mode
```bash
# Enable debug logging
DEBUG_MODE=true mvn test
```

## 📝 Contributing

### Adding New Tests
1. Create test class in `src/test/java/com/hellobooks/tests/`
2. Extend appropriate base class
3. Add test methods with proper annotations
4. Update `testng.xml` if needed

### Adding New Page Objects
1. Create page class in `src/main/java/com/hellobooks/pages/`
2. Extend `BasePage` class
3. Use `@FindBy` annotations for elements
4. Implement page-specific methods

### Code Standards
- Follow Java naming conventions
- Add comprehensive comments
- Use meaningful test method names
- Include proper assertions

## 📞 Support

For issues and questions:
1. Check troubleshooting section
2. Review test logs and screenshots
3. Check defect log for known issues
4. Create new defect entry if needed

## 📄 License

This project is for educational and testing purposes only.

---

**Happy Testing! 🚀**
