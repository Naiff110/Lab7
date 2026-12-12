# UCRS Lab 07 — Regression Testing & GitHub Actions CI

- **Student:** نايف سعود العنزي
- **Student ID:** 202205517
- **Course:** SENG364 — Software Testing

## Repository Contents
- `pom.xml` — Maven build and JUnit 5 configuration
- `src/main/java/ucrs/DomainAndServices.java` — UCRS domain models and services
- `src/test/java/ucrs/RegressionTest.java` — Automated regression tests (`REG01`–`REG08`)
- `src/test/java/ucrs/WaitlistServiceTest.java` — Automated waitlist feature tests (`NEW01`–`NEW02`)
- `.github/workflows/regression.yml` — GitHub Actions CI workflow running `mvn -B test`

## How to Run Locally
```bash
mvn test
