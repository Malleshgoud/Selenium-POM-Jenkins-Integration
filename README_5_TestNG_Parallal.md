# Selenium TestNG Parallel Execution Guide

This guide explains how to run the [Selenium-POM-Jenkins-Integration](https://github.com/Malleshgoud/Selenium-POM-Jenkins-Integration) Java automation framework locally and through Docker Selenium Grid, including parallel TestNG execution, reporting, Jenkins, and GitHub Actions.

> **Scope:** This README documents the parallel-testing setup discussed for this project. If the repository already has a main `README.md`, merge these sections into it or save this guide as `TESTNG_PARALLEL_EXECUTION.md` to avoid replacing other project documentation.

## 1. Prerequisites

| Tool | Purpose |
| --- | --- |
| Git | Clone the project |
| JDK 21 | Compile and run Java tests |
| Maven | Run the TestNG suite |
| Chrome | Local Chrome tests |
| Docker Engine / Docker Desktop | Run Linux containers |
| Docker Compose | Orchestrate Chrome Grid and Maven services |

Docker must be running before using Compose. For local tests, ensure the selected browser is installed.

## 2. Clone the repository

```bash
git clone https://github.com/Malleshgoud/Selenium-POM-Jenkins-Integration.git
cd Selenium-POM-Jenkins-Integration
```

Run all commands below from the folder containing `pom.xml`, `testng.xml`, and `docker-compose.yml`.

## 3. TestNG parallel configuration

In `testng.xml`, configure the existing suite element as follows, preserving the project's `<listeners>`, `<test>`, and `<classes>` entries:

```xml
<suite name="Selenium Parallel Suite"
       parallel="classes"
       thread-count="2">
```

- `parallel="classes"`: independent test classes may run concurrently.
- `thread-count="2"`: at most two suite worker threads.
- Methods in a given test class remain sequential in this mode.
- Include at least two independent test classes to demonstrate class-level concurrency.
- Keep dependent end-to-end steps in the same test flow; do not split them into independent parallel tests.

**Verify** that Maven Surefire is configured to use this `testng.xml`. Otherwise, the command may run a different suite.

## 4. Thread-safe WebDriver lifecycle

The project uses `ThreadLocal<WebDriver>` in `DriverFactory.java`:

```java
private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

public static WebDriver getDriver() {
    return driver.get();
}

public static void setDriver(WebDriver instance) {
    driver.set(instance);
}
```

Each test thread should initialize and use its own browser session. For remote Chrome execution, the factory uses a `RemoteWebDriver` pointing at Selenium Grid; for local execution it uses `ChromeDriver`.

Clean up the current thread's driver after screenshots and other failure evidence have been captured:

```java
public static void quitDriver() {
    WebDriver currentDriver = driver.get();
    try {
        if (currentDriver != null) {
            currentDriver.quit();
        }
    } finally {
        driver.remove();
    }
}
```

Do not share mutable test state, page objects, or the same WebDriver session across concurrent tests. Keep ExtentTest reporting state thread-local as well.

## 5. Run locally

With JDK, Maven and Chrome installed:

```bash
mvn clean test -Dbrowser=chrome -Dremote=false
```

For Windows PowerShell:

```powershell
mvn clean test "-Dbrowser=chrome" "-Dremote=false"
```

Inspect the console output, TestNG results and Extent Report. Different thread IDs indicate separate TestNG workers but do **not** alone prove simultaneous browser sessions.

## 6. Docker Selenium Grid configuration

The repository's `docker-compose.yml` has two services:

- **`chrome`**: Selenium Standalone Chrome Grid.
- **`selenium-tests`**: Maven/TestNG automation container, which waits for Grid health and connects to `http://chrome:4444`.

For a two-slot Chrome Grid, the relevant settings under the **existing** `chrome` service are:

```yaml
services:
  chrome:
    image: selenium/standalone-chrome:4.54.0-20261124
    shm_size: "2gb"
    environment:
      SE_NODE_MAX_SESSIONS: "2"
      SE_NODE_OVERRIDE_MAX_SESSIONS: "true"
    ports:
      - "4444:4444"
      - "7900:7900"
```

**Merge** this snippet into the existing Compose file. Keep its working health check, `depends_on`, Maven command, and report volume mounts. Do not create duplicate `environment:` keys.

> **Resource caution:** Two concurrent Chrome sessions plus Maven can consume considerable RAM. On a low-memory Docker Desktop setup, start with one session or increase Docker resources if needed. `SE_NODE_OVERRIDE_MAX_SESSIONS` overrides Selenium's usual recommendation and should be used cautiously.

The automation service uses environment selections `TEST_ENV` (default `qa`) and `TEST_BROWSER` (default `chrome`) and launches Maven with remote execution enabled.

## 7. Run through Docker Compose

From the project root:

```bash
docker info
docker compose config
docker compose up --build --abort-on-container-exit --exit-code-from selenium-tests
```

Compose starts Chrome Grid, waits for the configured health check, then starts the Maven test service. The command returns the test service's exit code.

After execution, clean up:

```bash
docker compose down
```

This removes the Compose-managed containers and network, not the Docker images by default. An exit code of 137 from Chrome **during Compose shutdown** is not, by itself, proof that tests failed; inspect the Maven result and container logs.

## 8. Confirm actual parallel execution

While tests are running, open [Selenium Grid UI](http://localhost:4444/ui).

Check for:

1. Two registered Chrome slots and **Max. Concurrency: 2**.
2. Two active sessions at the **same time** when independent tests overlap.
3. Different session IDs and thread IDs.
4. Successful test completion and correct report entries.

For troubleshooting, log the current thread and remote session ID after driver initialization:

```java
System.out.println("Thread ID: " + Thread.currentThread().getId());

if (DriverFactory.getDriver() instanceof RemoteWebDriver) {
    RemoteWebDriver remote = (RemoteWebDriver) DriverFactory.getDriver();
    System.out.println("Session ID: " + remote.getSessionId());
}
```

Two registered slots are **capacity**, not evidence that two sessions ran simultaneously.

## 9. Reports and screenshots

The project preserves automation output in locations such as:

```text
reports/
screenshots/
logs/
target/surefire-reports/
```

- **Extent Report:** human-readable execution details and screenshots where configured.
- **TestNG / Surefire XML:** machine-readable test results for CI.
- **Screenshots:** capture before quitting a failed test's WebDriver.

Check actual output paths and the report filename against the framework's reporting configuration. Docker bind mounts preserve generated files on the host. GitHub Actions uploads report artifacts for download.

## 10. Jenkins Docker pipeline

The separate `Jenkinsfile.docker` builds the automation image, runs Compose, collects test results, publishes available reports, and cleans up.

1. Open the `Selenium-Docker-Jenkins-Pipeline` job.
2. Select **Build with Parameters**.
3. Choose `qa` and `chrome`.
4. Verify test results, Extent Report, and cleanup in the build logs.

**Portability note:** The existing Windows Jenkins setup uses a user-specific `docker-compose.exe` path. Anyone cloning this repository must adapt Docker executable access for their own Jenkins agent; that path will not work on other machines unchanged.

## 11. GitHub Actions Docker workflow

Workflow: `.github/workflows/selenium-docker.yml`.

1. Open the repository's **Actions** tab.
2. Select **Selenium Docker Grid Tests**.
3. Choose **Run workflow**, branch, `qa`/`uat`, and `chrome`.
4. Inspect the job logs and download the test-report artifact.

The workflow runs on a GitHub-hosted Ubuntu runner. Generated report files may need a permission/ownership correction before `actions/upload-artifact` can read them. Preserve the existing permission-fix step if present.

## 12. Troubleshooting

| Symptom | Check |
| --- | --- |
| Docker API pipe / daemon error | Start Docker Desktop / Engine; run `docker info` |
| `docker compose` unknown in Windows Jenkins | Verify the Compose executable path for the Jenkins agent |
| Grid UI works but Compose says `unhealthy` | Inspect `docker inspect <chrome-container> --format '{{json .State.Health}}'` and the health-check command |
| Maven service does not start | Confirm Chrome passes `service_healthy` dependency |
| Only one browser runs | Confirm at least two independent test classes, Grid slots and available memory |
| Tests interfere with each other | Check ThreadLocal driver ownership, shared test data and per-test cleanup |
| Test data file not found inside container | Verify exact path/case and that the file is included in Docker build context |
| Report artifact upload says `EACCES` | Check file permissions/ownership of Docker-generated screenshots and reports |
| Extent Report missing | Verify output path, bind mount and configured HTML filename |

## 13. Best practices

- Start with `parallel="classes"` and `thread-count="2"`.
- Keep test classes independent and avoid shared mutable state.
- Use one WebDriver session per executing test thread.
- Always call `quit()` and `ThreadLocal.remove()` during teardown.
- Keep Extent reporting and screenshot handling thread-safe.
- Confirm actual session overlap in Grid rather than relying only on thread IDs.
- Monitor memory before increasing Grid concurrency.
- Run locally first, then validate Jenkins and GitHub Actions.

## Further references

- [TestNG documentation](https://testng.org/)
- [Selenium Docker images](https://github.com/SeleniumHQ/docker-selenium)
- [Docker Compose documentation](https://docs.docker.com/compose/)
- [GitHub Actions documentation](https://docs.github.com/actions)
