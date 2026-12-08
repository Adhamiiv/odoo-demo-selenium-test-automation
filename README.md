# odoo-demo-selenium-test-automation
UI test automation for Odoo using Selenium WebDriver, Java, TestNG and Maven. Covers the top bar (company, status, menus, logout) and apps like Discuss, Contacts, Calendar, To-do, Appointments and Knowledge.
# Odoo UI Test Automation (Selenium + Java + TestNG)

Automated UI tests for [Odoo](https://www.odoo.com), written in Java with Selenium WebDriver and TestNG.
The top bar tests use the Page Object Model. All tests run against Odoo's public demo
(`https://master.odoo.com/saas_master/demo/`), which builds a fresh demo database and logs in as admin automatically.

## What is tested (59 tests)

| Area | Class | Tests | Browser | Style |
|---|---|---|---|---|
| Top bar: user status | `UserStatusTest` | 4 | Edge | independent |
| Top bar: log out | `LogoutTest` | 1 | Edge | independent |
| Top bar: company switcher | `CompanyTest` | 2 | Edge | independent |
| Top bar: panels, menus, dialogs | `TopBarMenuTest` | 9 | Edge | independent |
| Discuss (chat) | `Discuss` | 14 | Chrome | chained |
| Contacts | `Contacts` | 5 | Chrome | chained |
| Calendar | `Calendar` | 6 | Chrome | chained |
| To-do | `ToDo` | 6 | Chrome | chained |
| Appointments | `Appointments` | 6 | Chrome | chained |
| Knowledge | `Knowledge` | 6 | Chrome | chained |

- **Independent** tests each open a fresh browser and demo database (`@BeforeMethod` / `@AfterMethod`).
- **Chained** tests share one browser and run in order with `dependsOnMethods`
  (for example create, edit, search, delete). If one fails, the tests after it are skipped.

## Tech stack
- Java 25
- Selenium WebDriver 4.54.0
- TestNG 7.12.0
- Maven

## Project structure
```
pom.xml                          Maven dependencies and Java version
testng.xml                       TestNG suite (which classes to run)
src/main/java/TopBarPage/        TopBarPage.java - page object for the top bar
src/test/java/Test/              all test classes
```

## Getting started
1. Install JDK 25, Microsoft Edge and Google Chrome.
2. Clone the repo and open it in IntelliJ IDEA (or any Maven-aware IDE).
3. Let Maven download the dependencies.
4. Run `testng.xml`, or run a single test class or `@Test` method.

Selenium Manager downloads the matching browser driver automatically.

## Notes
- The first page load of each demo can take 1-2 minutes while Odoo builds the database.
- `testng.xml` currently lists `UserStatusTest`, `LogoutTest` and `CompanyTest` (7 tests).
  Add other classes to it, or run them directly.
- Many assertions check exact English UI text, and locators depend on Odoo's internal class names,
  so an Odoo update can require locator or text changes.
