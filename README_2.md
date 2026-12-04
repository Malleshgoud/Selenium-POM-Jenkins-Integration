# Selenium Automation Framework

## Overview

This project is a Selenium Test Automation Framework developed using Java, TestNG, Maven, Jenkins, and Page Object Model (POM) design pattern. The framework automates the end-to-end purchase flow of the SauceDemo application and follows enterprise-level automation framework practices.

---

## Tech Stack

- Java 21
- Selenium WebDriver 4
- TestNG
- Maven
- Jenkins
- Git & GitHub
- Extent Reports
- Page Object Model (POM)

---

## Framework Features

### Design Patterns

- Page Object Model (POM)
- Base Page Architecture
- Base Test Architecture

### Utilities

- ConfigReader Utility
- WaitUtils Utility
- ScreenshotUtils Utility
- JavaScriptUtils Utility
- DriverFactory Utility

### Reporting

- Extent Reports
- Step-Level Execution Logging
- Screenshot Attachments
- Failure Screenshot Capture
- Build Artifact Archiving in Jenkins

### CI/CD

- GitHub Integration
- Jenkins Freestyle Project
- Jenkins Pipeline
- Jenkinsfile (Pipeline as Code)

### Browser Support

- Google Chrome
- Microsoft Edge
- Mozilla Firefox

### Runtime Browser Execution

Local Execution:

```bash
mvn clean test
```

Chrome Execution:

```bash
mvn -Dbrowser=chrome clean test
```

Edge Execution:

```bash
mvn -Dbrowser=edge clean test
```

Firefox Execution:

```bash
mvn -Dbrowser=firefox clean test
```

Browser selection is supported through:

- config.properties
- Maven Command Line Parameters
- Jenkins Build Parameters

---

## Project Structure

```text
src
├── main
│   ├── pages
│   ├── utils
│   └── listeners
│
├── test
│   └── tests

reports
screenshots
testng.xml
pom.xml
Jenkinsfile
```

---

## Automated Test Scenario

End-to-End Purchase Flow

1. Launch Application
2. Login
3. Add Product To Cart
4. Verify Product In Cart
5. Checkout
6. Complete Purchase
7. Verify Order Confirmation
8. Logout

---

## Challenges Faced & Solutions

### Challenge 1: Jenkins Pipeline Setup After OS Reinstallation

Issue:

- Jenkins, Git, Maven, and IntelliJ were reinstalled after OS formatting.

Solution:

- Reconfigured JDK 21
- Reconfigured Maven
- Recreated Jenkins Freestyle Job
- Recreated Jenkins Pipeline Job
- Restored Jenkinsfile from GitHub

---

### Challenge 2: Extent Report Screenshots Not Displaying

Issue:

- Screenshots were being generated but appeared as broken images in Extent Reports.

Solution:

- Standardized report and screenshot folder structure
- Corrected relative screenshot paths
- Successfully attached screenshots in reports

---

### Challenge 3: Jenkins Report Styling (CSS) Not Loading

Issue:

- Extent Report displayed correctly during local execution but styling was missing in Jenkins.

Solution:

- Configured HTML Publisher Plugin
- Published Extent Reports through Jenkins
- Archived reports as build artifacts

---

### Challenge 4: Selenium Failure in Jenkins

Issue:

- Checkout page elements were not found during Jenkins execution.

Solution:

- Added proper synchronization
- Added explicit waits
- Added URL validation checks after navigation

---

### Challenge 5: Cross Browser Execution

Issue:

- Browser selection required code changes.

Solution:

- Implemented browser selection using runtime parameters
- Added dynamic browser initialization through DriverFactory

---

## Current Framework Status

Completed:

- POM Framework
- Extent Reports
- Screenshot Attachments
- Cross Browser Support
- Jenkins Freestyle Execution
- Jenkins Pipeline Execution
- GitHub Integration
- Runtime Browser Parameterization

---

## Future Enhancements

- Log4j2 Logging
- Data Driven Testing
- Parallel Execution
- Selenium Grid
- Docker Integration
- Allure Reporting
- GitHub Actions
- Cloud Execution Support

---

## Author

Mallesh Goud

Senior QA Automation Engineer

Hyderabad, India