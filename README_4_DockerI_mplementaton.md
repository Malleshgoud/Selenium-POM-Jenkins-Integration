What Docker is and why we need it.
What a Docker image and container are.
What we implemented in your Selenium project.
Why we created a Dockerfile.
Why we used Docker Compose.
How Selenium Grid communicates with your tests.
How to rebuild everything from scratch.
The errors we encountered and how we fixed them.
📘 Docker + Selenium Automation Framework: Complete Learning Notes
Part 1: What Is Docker?
1. Why do we need Docker?

Imagine you develop a Selenium automation framework on your Windows laptop.

Your project requires:

Java 21
Maven
Selenium
TestNG
Chrome
ChromeDriver
Excel test data
Extent Reports

Everything works on your laptop.

Now another QA engineer downloads your project.

Their machine might have:

Java 17
A different Chrome version
Different environment variables
Missing Maven dependencies

As a result, your framework might fail.

Docker helps us create a consistent execution environment.

Instead of configuring every machine manually, we package the required execution environment into Docker images.

Part 2: Understand Docker Image vs Docker Container

This is the most important concept.

Docker Image

Think of a Docker image as a blueprint.

It defines the environment required to run your application.

For your project, the custom image contains:

Java and Maven
Selenium automation source code
Maven dependencies
TestNG tests
Excel resources

Your custom Docker image was named:

selenium-automation:v1
Docker Container

A container is a running instance created from an image.

For example:

docker run selenium-automation:v1

Docker creates a container using that image and executes its configured command.

Docker documents images as packages used to start containers.

Remember
Docker Image	Docker Container
Blueprint	Running instance
Created using Dockerfile	Created using image
Reusable	Can be started and stopped
Example: selenium-automation:v1	Example: selenium-tests-1

Interview answer:

A Docker image is a reusable package containing an application and its required environment. A Docker container is an isolated instance created from that image.

Part 3: What Did We Implement in Your Project?

Your Selenium automation framework already existed.

You did not create a new Selenium framework for Docker.

Instead, you made your existing framework executable inside Docker.

Before Docker Integration

Your execution flow was:

Open your IDE.
Execute TestNG tests.
Java initializes ChromeDriver.
Chrome opens on your Windows machine.
Selenium executes test steps.
Extent Reports generates the HTML report.
After Docker Integration

Your execution flow became:

Docker Compose starts the Selenium Chrome container.
Docker Compose starts your Maven test container.
Maven executes TestNG tests.
Your framework creates a RemoteWebDriver.
The remote driver connects to Selenium Grid.
Selenium Grid launches Chrome inside its container.
Test steps execute.
Reports and screenshots are saved.
Browser sessions close.
Maven returns the test execution result.

Selenium Grid accepts remote WebDriver requests and executes them using the browsers it manages.

Part 4: Install Docker Desktop

You installed Docker Desktop on your Windows machine.

Your setup uses:

Component	Configuration
OS	Windows 11 Pro
Processor	Intel x86_64
Docker	Docker Desktop
Backend	WSL2
Container OS	Linux
Automation language	Java
Build tool	Maven
Test framework	TestNG
Verify Docker

Open PowerShell.

docker --version

Next:

docker compose version
 

Check Docker Engine:

docker info

If Docker Engine is running correctly, these commands should return Docker information.

Part 5: Understand Your Dockerfile

You created a Dockerfile in your Selenium project.

The Dockerfile tells Docker how to build your automation image.

Your implementation uses this structure:

FROM maven:3.10.3-eclipse-temurin-21
 
WORKDIR /app
 
COPY pom.xml .
 
RUN mvn dependency:go-offline -B
 
COPY . .
 
CMD ["mvn", "clean", "test"]

Let's understand each instruction.

Step 1: FROM
FROM maven:3.10.3-eclipse-temurin-21

This is the base image.

It provides the Maven and Java environment used by your tests.

You don't need to manually install Java and Maven inside the container.

Step 2: WORKDIR
WORKDIR /app

This defines the working directory inside the Docker image.

Your project files will be available under:

/app

Remember:

Windows project directory: D:\Selenium-POM-Jenkins-Integration\Selenium-POM-Jenkins
Docker working directory: /app

These are different filesystems.

Step 3: COPY pom.xml
COPY pom.xml .
 

Copies your Maven pom.xml into the container's working directory.

Step 4: Download Maven Dependencies
RUN mvn dependency:go-offline -B

This prepares Maven dependencies during image building.

It helps Docker reuse the cached dependency layer when your application source code changes.

Step 5: Copy Project Files
COPY . .

Copies the project files included in the Docker build context.

For example:

/app/pom.xml
/app/src/main/java
/app/src/test/java
/app/src/test/resources
Step 6: Execute Tests
CMD ["mvn", "clean", "test"]

Defines the default command to execute when the container starts.

Important: Your Docker Compose file can override this command to pass browser, environment, and Selenium Grid configuration.

Part 6: Build Your First Docker Image

Open PowerShell.

Navigate to your project:

cd "D:\Selenium-POM-Jenkins-Integration\Selenium-POM-Jenkins"

Build your image:

docker build -t selenium-automation:v1 .
Command Explanation
Command	Meaning
docker build	Build Docker image
-t	Assign image name and tag
selenium-automation	Image name
v1	Image tag
.	Current directory as build context

After successful execution, verify:

docker images

Example:

REPOSITORY           TAG
selenium-automation  v1

Remember: Building an image does not mean Selenium tests have executed.

It only prepares the image.

Part 7: Why Did We Need Selenium Grid?

Your custom Maven image is intended to execute Java automation tests.

But we also need a browser.

Instead of installing Chrome into the Maven image, we used a separate Selenium Chrome image.

Your setup uses:

selenium/standalone-chrome:4.54.0-20261124
 

This image provides a Selenium Grid endpoint together with Chrome.

Why separate containers?

Because they have different responsibilities.

Maven Container	Chrome Container
Executes Java	Runs Chrome
Executes TestNG	Accepts WebDriver sessions
Reads Excel	Executes browser commands
Generates reports	Manages browser sessions
Uses Maven	Uses Selenium Grid

This separation allows the test execution environment and browser environment to be managed independently.

Part 8: Understand RemoteWebDriver

Before Docker, your framework could use:

WebDriver driver = new ChromeDriver();

This launches Chrome locally.

For Docker Grid execution, your framework uses RemoteWebDriver.

Example:

ChromeOptions options =
        new ChromeOptions();
 
WebDriver driver =
        new RemoteWebDriver(
                new URL("http://chrome:4444"),
                options
        );

Required imports:

import java.net.URL;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

The RemoteWebDriver constructor gives Selenium the Grid address and browser options.

Important Question: Why chrome:4444?

Your Docker Compose service is named:

chrome:

Docker Compose lets containers communicate using service names on their shared network.

Therefore, from the Maven container:

http://chrome:4444

But from your Windows laptop:

http://localhost:4444
Remember

Inside Docker Compose:

http://chrome:4444

Outside Docker, from Windows:

http://localhost:4444

This distinction is extremely important when debugging remote browser execution.

Part 9: Why Did We Create docker-compose.yml?

Without Docker Compose, you would need to manually manage multiple containers and their network configuration.

With Docker Compose, you describe both services in a single YAML file.

Docker Compose supports defining services, networks, and volumes together.

Simplified Example of Your Setup

This example illustrates your implementation. It is not a complete copy of your existing Compose file.

services:
 
  chrome:
    image: selenium/standalone-chrome:4.54.0-20261124
 
    shm_size: 2gb
 
    ports:
      - "4444:4444"
 
  selenium-tests:
    build: .
 
    image: selenium-automation:v1
 
    depends_on:
      - chrome
 
    command:
      - mvn
      - clean
      - test
      - -Denv=QA
      - -Dbrowser=chrome
      - -Dremote=true
      - -Dgrid.url=http://chrome:4444
 
    volumes:
      - ./reports:/app/reports

Your actual Compose configuration also includes service-health handling and environment selection.

Understand Each Setting

services

Defines the containers Compose should manage.

image

Specifies the Docker image.

build

Specifies where Docker should build an image.

depends_on

Defines a dependency between services. For readiness checks, use the health-check configuration in your existing Compose file.

command

Runs Maven with the selected test configuration.

volumes

Maps a local directory into the container.

Part 10: How Do Reports Reach Your Windows Machine?

Your configuration includes:

volumes:
  - ./reports:/app/reports

The left side is the host directory:

./reports

The right side is the container directory:

/app/reports

Suppose your framework generates:

/app/reports/screenshots/login.png

That file becomes available under your Windows project's:

reports/screenshots/login.png

This is why your HTML reports and screenshots remain accessible outside Docker.

Key concept: This is a bind mount, not something copied back into the Docker image.

Part 11: How Does Your Excel DataProvider Work?

Your project uses Excel-driven testing.

Your Excel file is located at:

src/test/resources/testData/TestData.xlsx

Your DataProvider calls:

@DataProvider(name = "loginData")
public Object[][] loginData() {
 
    return ExcelUtils.getTestData("LoginData");
}

Your Excel utility uses:

private static final String TEST_DATA_PATH =
        "testData/TestData.xlsx";

The classloader loads the workbook.

Your DataProvider converts the Excel rows into arguments for your TestNG test.

Important Error We Fixed

Initially, your code used:

"testdata/TestData.xlsx"

But the real folder was:

testData

Linux is case-sensitive.

After correcting the path, the test successfully loaded the Excel data.

Lesson learned: Always verify exact resource paths inside Linux containers.

Part 12: How Do ThreadLocal and Extent Reports Fit In?

Your framework uses:

ThreadLocal<WebDriver>
 

This keeps each test thread's WebDriver reference separate.

You also updated:

ThreadLocal<ExtentTest>

This keeps separate Extent Report test references for different execution threads.

Screenshot Handling

Your ScreenshotUtils:

Checks whether WebDriver exists.
Captures a screenshot.
Saves it to reports/screenshots.
Returns its relative path.
Attaches it to the appropriate Extent Report entry.

We added null checks because your earlier DataProvider failure occurred before browser initialization.

Remember: ThreadLocal does not create a WebDriver. It only helps manage the driver reference associated with a thread.

Part 13: Execute the Entire Framework From Scratch

These are your practical commands.

Step 1: Start Docker Desktop

Make sure Docker Engine is running.

Step 2: Open PowerShell
cd "D:\Selenium-POM-Jenkins-Integration\Selenium-POM-Jenkins"
Step 3: Verify the Compose Configuration
docker compose config

This displays the resolved Compose configuration.

Step 4: Build the Images
docker compose build
Step 5: Execute Your Selenium Tests
docker compose up --build --abort-on-container-exit --exit-code-from selenium-tests
Understand This Command
Option	Purpose
docker compose up	Starts services
--build	Builds images before starting
--abort-on-container-exit	Stops other containers when one exits
--exit-code-from selenium-tests	Uses the test container's exit code

Docker documents these options for docker compose up.

Step 6: Check Execution Results

Your successful logs showed:

PASSED : verifyEndToEndPurchase
 
Browser Closed
 
Extent Report Generated
 
Tests run: 1
Failures: 0
Errors: 0
Skipped: 0
 
BUILD SUCCESS

This confirmed that the Docker implementation was working.

Step 7: Examine Reports
Get-ChildItem -Recurse .\reports
Step 8: Stop and Remove Compose Containers
docker compose down

This removes the Compose containers and network. It does not delete your project's bind-mounted report files.

Part 14: Important Docker Commands for Daily Practice
Command	Purpose
docker --version	Check Docker version
docker images	List images
docker ps	List running containers
docker ps -a	List all containers
docker compose ps	Check Compose service status
docker compose config	Display resolved configuration
docker compose build	Build service images
docker compose up	Start services
docker compose down	Stop and remove Compose services
docker compose logs	View service logs
Rebuild Without Cache
docker compose build --no-cache

Useful when troubleshooting stale build contents.

Inspect Excel Files Inside Your Container
docker compose run --rm --no-deps --entrypoint sh selenium-tests -c 'find /app -type f -iname "*.xlsx"'

This command helped us discover your Excel file's real directory:

/app/src/test/resources/testData/TestData.xlsx
Part 15: Errors We Encountered During Implementation
Error	Root Cause	Fix
Screenshot WebDriver null	Browser not initialized before failure handling	Added null validation
ExtentTest null	Report reference not initialized	Added defensive reporting
Shared ExtentTest	Static reference shared between tests	Introduced ThreadLocal
Excel FileNotFoundException	Incorrect file location lookup	Switched to classpath loading
Excel resource not found	testdata vs testData	Corrected capitalization
Chrome container stopping	Compose shutdown after test completion	Confirmed expected behavior

These are excellent real-world troubleshooting scenarios to remember for automation and DevOps interviews.

Part 16: What Exactly Have You Achieved?

You converted your existing Selenium POM framework into a containerized automation testing solution.

You now have:

✅ Java Selenium framework
✅ TestNG test execution
✅ Maven build management
✅ Excel data-driven testing
✅ Extent Reports and screenshots
✅ Dockerized Maven test execution
✅ Dockerized Chrome browser execution
✅ Selenium Grid integration
✅ RemoteWebDriver configuration
✅ Docker Compose orchestration
✅ Successful end-to-end purchase test

Your Verified Result

1 test executed, 1 passed, 0 failed.

Part 17: Interview Explanation

Question: Explain how you implemented Docker in your Selenium automation framework.

You can answer:

I integrated Docker into my existing Java Selenium TestNG automation framework to provide a consistent test execution environment.

First, I created a Dockerfile using a Maven image with Java 21. The Dockerfile copies my automation project, prepares Maven dependencies, and configures Maven test execution.

Next, I used Docker Compose to manage two services: a Maven test execution service and a standalone Selenium Chrome service.

I configured RemoteWebDriver to connect to Selenium Grid using the internal Docker service address http://chrome:4444.

I also configured a bind mount to preserve Extent Reports and screenshots on the host machine.

My framework supports Excel-driven testing, and I updated the Excel utility to load test resources through the classpath.

Finally, I executed my end-to-end purchase test using Docker Compose and verified that it passed successfully.

I also resolved issues involving resource-path case sensitivity, null WebDriver references, and Extent Report initialization.

A Dockerfile contains instructions for building a Docker image. The Docker image contains the application and required environment. A Docker container is an instance created from that image.

To run Test execution, I used the command: open PowerShell, navigate to the project directory, and execute:
docker compose up --build --abort-on-container-exit --exit-code-from selenium-tests
