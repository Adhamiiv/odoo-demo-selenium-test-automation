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

public class Appointments {
    WebDriver driver;
    String typeName = "Test Appointment QA";
    String editedName = "Test Appointment QA Edited";

    // test case that the Appointments app opens from the main menu
    @Test
    public void goToOdooAppointments() {
        // a fixed window size keeps every button in the same place
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        driver = new ChromeDriver(options);
        driver.get("https://master.odoo.com/saas_master/demo/");

        appointmentsOdoo();
    }

    // test case that the user can create an appointment type
    @Test(dependsOnMethods = "goToOdooAppointments")
    public void createAppointmentTest() {
        createAppointment();
    }

    // test case that the Preview button opens the public booking page
    @Test(dependsOnMethods = "createAppointmentTest")
    public void previewAppointmentTest() {
        previewAppointment();
    }

    // test case that the user can rename his appointment type
    @Test(dependsOnMethods = "previewAppointmentTest")
    public void editAppointmentTest() {
        editAppointment();
    }

    // test case that search finds the appointment type by its name
    @Test(dependsOnMethods = "editAppointmentTest")
    public void searchAppointmentTest() {
        searchAppointment();
    }

    // test case that the user can delete his appointment type
    @Test(dependsOnMethods = "searchAppointmentTest")
    public void deleteAppointmentTest() {
        deleteAppointment();
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }

    public void appointmentsOdoo() {
        By appointmentsLink = By.cssSelector("[href=\"/odoo/appointments\"]");
        WebElement linkDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(appointmentsLink));
        linkDriver.click();
        // the New button appears only when the page is ready
        By newButton = By.cssSelector(".o-kanban-button-new");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(newButton));
    }

    public void createAppointment() {
        driver.findElement(By.cssSelector(".o-kanban-button-new")).click();
        // Odoo first asks which kind of appointment we want
        By meetingPreset = By.xpath("//button[contains(@class,"
                + "'o_appointment_template_card')][contains(.,'Meeting')]");
        WebElement presetDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(meetingPreset));
        presetDriver.click();
        By nameBox = By.cssSelector("textarea[placeholder='e.g. \"Technical Demo\"']");
        WebElement nameDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(nameBox));
        nameDriver.clear();
        nameDriver.sendKeys(typeName);
        saveAppointment(typeName);
        backToList();
        // the new appointment type is a card in the list
        By myCard = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + typeName + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(myCard));
    }

    public void previewAppointment() {
        openConfigure(typeName);
        // Preview opens the booking page the customer sees
        By previewButton = By.cssSelector("button[name='action_customer_preview']");
        WebElement previewDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(previewButton));
        previewDriver.click();
        // the booking page opens in the same tab
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.urlContains("/appointment/"));
        By page = By.tagName("body");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(page, typeName));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(page, "Pick a Time"));
        // go back to the form of the appointment type
        driver.navigate().back();
        By nameBox = By.cssSelector("textarea[placeholder='e.g. \"Technical Demo\"']");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(nameBox));
    }

    public void editAppointment() {
        By nameBox = By.cssSelector("textarea[placeholder='e.g. \"Technical Demo\"']");
        WebElement nameDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(nameBox));
        nameDriver.clear();
        nameDriver.sendKeys(editedName);
        saveAppointment(editedName);
        backToList();
        // the card now shows the new name
        By myCard = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + editedName + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(myCard));
    }

    public void saveAppointment(String name) {
        By saveButton = By.cssSelector(".o_form_button_save");
        WebElement saveDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(saveButton));
        saveDriver.click();
        // the name in the breadcrumb shows when the record is saved
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector(".o_last_breadcrumb_item"), name));
    }

    public void backToList() {By backLink = By.cssSelector(".o_breadcrumb .o_back_button a");
        WebElement backDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(backLink));
        backDriver.click();
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".o_kanban_renderer")));
    }

    public void openConfigure(String name) {
        // the Configure button is inside the card of the appointment type
        By configure = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + name + "')]"
                + "//button[normalize-space(.)='Configure']");
        WebElement configureDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(configure));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", configureDriver);
        By nameBox = By.cssSelector("textarea[placeholder='e.g. \"Technical Demo\"']");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(nameBox));
    }

    public void searchAppointment() {
        By searchBox = By.cssSelector("input.o_searchview_input");
        WebElement searchDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(searchBox));
        searchDriver.sendKeys(editedName);
        searchDriver.sendKeys(Keys.ENTER);
        // the search chip shows the name, and only one card is left
        By chip = By.xpath("//*[contains(@class,'o_searchview_facet')]"
                + "[contains(.,'" + editedName + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(chip));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector(".o_pager"), "1-1 / 1"));
        // remove the search again
        By removeChip = By.xpath("//*[contains(@class,'o_searchview_facet')]"
                + "[contains(.,'" + editedName + "')]"
                + "//*[contains(@class,'o_facet_remove')]");
        driver.findElement(removeChip).click();
    }

    public void deleteAppointment() {
        openConfigure(editedName);
        // Delete is in the Actions menu at the top
        By actionsMenu = By.cssSelector(".o_cp_action_menus .dropdown-toggle");
        WebElement menuDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(actionsMenu));
        menuDriver.click();
        By deleteItem = By.xpath("//*[contains(@class,'dropdown-item')]"
                + "[normalize-space(.)='Delete']");
        WebElement deleteDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(deleteItem));
        deleteDriver.click();
        // Odoo asks "Are you sure ...", the red Delete button confirms
        By confirmDelete = By.cssSelector(".o_dialog .btn-danger");
        WebElement confirmDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(confirmDelete));
        confirmDriver.click();
        // the card is gone from the list
        By myCard = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + editedName + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.invisibilityOfElementLocated(myCard));
    }
}