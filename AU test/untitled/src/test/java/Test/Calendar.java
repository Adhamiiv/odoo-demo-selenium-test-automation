package Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class Calendar {
    WebDriver driver;
    String meetingTitle = "Test Meeting QA";
    String editedTitle = "Test Meeting QA Edited";

    // test case that the Calendar app opens from the main menu
    @Test
    public void goToOdooCalendar() {
        // a fixed window size keeps every button in the same place
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        driver = new ChromeDriver(options);
        driver.get("https://master.odoo.com/saas_master/demo/");

        calendarOdoo();
    }

    // test case that the user can create a meeting
    @Test(dependsOnMethods = "goToOdooCalendar")
    public void createMeetingTest() {
        createMeeting();
    }

    // test case that the user can change the title of his meeting
    @Test(dependsOnMethods = "createMeetingTest")
    public void editMeetingTest() {
        editMeeting();
    }

    // test case that the calendar shows the month view and goes back to week
    @Test(dependsOnMethods = "editMeetingTest")
    public void changeViewTest() {
        changeView();
    }

    // test case that search finds the meeting by its name
    @Test(dependsOnMethods = "changeViewTest")
    public void searchMeetingTest() {
        searchMeeting();
    }

    // test case that the user can delete his meeting
    @Test(dependsOnMethods = "searchMeetingTest")
    public void deleteMeetingTest() {
        deleteMeeting();
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }

    public void calendarOdoo() {
        By calendarLink = By.cssSelector("[href=\"/odoo/calendar\"]");
        WebElement linkDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(calendarLink));
        linkDriver.click();
        // the New button appears only when the calendar is ready
        By newButton = By.cssSelector(".o-calendar-button-new");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(newButton));
    }

    public void createMeeting() {
        driver.findElement(By.cssSelector(".o-calendar-button-new")).click();
        By subject = By.cssSelector("input[placeholder=\"e.g. Business Lunch\"]");
        WebElement subjectDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(subject));
        subjectDriver.sendKeys(meetingTitle);
        saveNewMeeting();
        // the meeting is on the calendar under its title
        By myMeeting = By.xpath("//div[contains(@class,'o_event')]"
                + "[contains(.,'" + meetingTitle + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(myMeeting));
    }

    public void editMeeting() {
        By myMeeting = By.xpath("//div[contains(@class,'o_event')]"
                + "[contains(.,'" + meetingTitle + "')]");
        WebElement meetingDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(myMeeting));
        meetingDriver.click();
        // the small popup of the meeting has an Edit button
        By editButton = By.cssSelector(".o_cw_popover_edit");
        WebElement editDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(editButton));
        editDriver.click();
        By subject = By.cssSelector("input[placeholder=\"e.g. Business Lunch\"]");
        WebElement subjectDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(subject));
        subjectDriver.clear();
        subjectDriver.sendKeys(editedTitle);
        saveEditedMeeting();
        // the calendar shows the same meeting with the new title
        By editedMeeting = By.xpath("//div[contains(@class,'o_event')]"
                + "[contains(.,'" + editedTitle + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(editedMeeting));
    }

    public void saveNewMeeting() {
        clickSave();
        // a new meeting has no id yet, the url changes when it is saved
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.not(ExpectedConditions.urlContains("/new")));
        backToCalendar();
    }

    public void saveEditedMeeting() {
        clickSave();
        // the name in the breadcrumb shows when the record is saved
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector(".o_last_breadcrumb_item"), editedTitle));
        backToCalendar();
    }

    public void clickSave() {
        // the save icon is at the top of the meeting form
        By saveButton = By.cssSelector(".o_form_button_save");
        WebElement saveDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(saveButton));
        saveDriver.click();
    }

    public void backToCalendar() {
        By backLink = By.cssSelector(".o_breadcrumb .o_back_button a");
        WebElement backDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(backLink));
        backDriver.click();
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".o_calendar_view")));
    }

    public void changeView() {
        By scaleButton = By.cssSelector(".scale_button_selection");
        driver.findElement(scaleButton).click();
        By monthOption = By.xpath("//*[contains(@class,'dropdown-item')]"
                + "[normalize-space(.)='Month']");WebElement monthDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(monthOption));
        monthDriver.click();
        // the button now says Month
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(scaleButton, "Month"));
        // go back to Week, so the other tests see the same view
        driver.findElement(scaleButton).click();
        By weekOption = By.xpath("//*[contains(@class,'dropdown-item')]"
                + "[normalize-space(.)='Week']");
        WebElement weekDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(weekOption));
        weekDriver.click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(scaleButton, "Week"));
    }

    public void searchMeeting() {
        By searchBox = By.cssSelector("input.o_searchview_input");
        WebElement searchDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(searchBox));
        searchDriver.sendKeys(editedTitle);
        searchDriver.sendKeys(Keys.ENTER);
        // the search chip shows the title, and the meeting is still there
        By chip = By.xpath("//*[contains(@class,'o_searchview_facet')]"
                + "[contains(.,'" + editedTitle + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(chip));
        By editedMeeting = By.xpath("//div[contains(@class,'o_event')]"
                + "[contains(.,'" + editedTitle + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(editedMeeting));
        // remove the search again, so the calendar is clean
        By removeChip = By.xpath("//*[contains(@class,'o_searchview_facet')]"
                + "[contains(.,'" + editedTitle + "')]"
                + "//*[contains(@class,'o_facet_remove')]");
        driver.findElement(removeChip).click();
    }

    public void deleteMeeting() {
        By editedMeeting = By.xpath("//div[contains(@class,'o_event')]"
                + "[contains(.,'" + editedTitle + "')]");
        WebElement meetingDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(editedMeeting));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", meetingDriver);
        // the small popup of the meeting opens with the details
        By popover = By.cssSelector(".o_cw_popover");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(popover));
        // the popup has a red Delete button
        By deleteButton = By.cssSelector(".o_cw_popover_delete");
        WebElement deleteDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(deleteButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteDriver);
        // Odoo asks "Are you sure ...", the red Delete button confirms
        By confirmDelete = By.cssSelector(".o_dialog .btn-danger");
        WebElement confirmDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(confirmDelete));
        confirmDriver.click();
        // wait (max 30 seconds) until the meeting is gone from the page
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.invisibilityOfElementLocated(editedMeeting));
    }
}