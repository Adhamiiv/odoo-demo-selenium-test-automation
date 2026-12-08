package Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class ToDo {
    WebDriver driver;
    String todoName = "Test To-do QA";
    String editedName = "Test To-do QA Edited";

    // test case that the To-do app opens from the main menu
    @Test
    public void goToOdooToDo() {
        // a fixed window size keeps every button in the same place
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        driver = new ChromeDriver(options);
        driver.get("https://master.odoo.com/saas_master/demo/");

        todoOdoo();
    }

    // test case that the user can add a task
    @Test(dependsOnMethods = "goToOdooToDo")
    public void createTodoTest() {
        createTodo();
    }

    // test case that the user can change the name of his task
    @Test(dependsOnMethods = "createTodoTest")
    public void editTodoTest() {
        editTodo();
    }

    // test case that search finds the task by its name
    @Test(dependsOnMethods = "editTodoTest")
    public void searchTodoTest() {
        searchTodo();
    }

    // test case that the user can mark his task as done
    @Test(dependsOnMethods = "searchTodoTest")
    public void completeTodoTest() {
        completeTodo();
    }

    // test case that the user can delete a task
    @Test(dependsOnMethods = "completeTodoTest")
    public void deleteTodoTest() {
        deleteTodo();
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }

    public void todoOdoo() {
        By todoLink = By.cssSelector("[href=\"/odoo/to-do\"]");
        WebElement linkDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(todoLink));
        linkDriver.click();
        // the New button appears only when the page is ready
        By newButton = By.cssSelector(".o-kanban-button-new");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(newButton));
    }

    public void createTodo() {
        clickNew();
        // New opens a small box with the title and an Add button
        By titleBox = By.cssSelector("input[placeholder='e.g. Send Invitations']");
        WebElement titleDriver;
        try {
            titleDriver = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.presenceOfElementLocated(titleBox));
        } catch (TimeoutException e) {
            // the first click can be lost while the page is still loading
            clickNew();
            titleDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.presenceOfElementLocated(titleBox));
        }((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", titleDriver);
        titleDriver.sendKeys(todoName);
        driver.findElement(By.cssSelector("button.o_kanban_add")).click();
        // the task is a card in the Inbox group
        By myTask = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + todoName + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(myTask));
    }

    public void editTodo() {
        openTask(todoName);
        // the title of a task is a text area in the form
        By titleBox = By.cssSelector(".o_form_sheet textarea");
        WebElement titleDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(titleBox));
        titleDriver.clear();
        titleDriver.sendKeys(editedName);
        saveTodo(editedName);
        backToList();
        // the card now shows the new name
        By myTask = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + editedName + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(myTask));
    }

    public void completeTodo() {
        openTask(editedName);
        // Done is in the "..." menu at the top of the task
        By moreButton = By.xpath("//button[normalize-space(.)='...']");
        WebElement moreDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(moreButton));
        moreDriver.click();
        By doneItem = By.xpath("//*[contains(@class,'dropdown-item')]"
                + "[normalize-space(.)='Done']");
        WebElement doneDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(doneItem));
        doneDriver.click();
        // the stage bar now shows Done as the current stage
        By doneStage = By.xpath("//button[contains(@class,'o_arrow_button')]"
                + "[normalize-space(.)='Done']");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.attributeContains(doneStage, "class",
                        "o_arrow_button_current"));
        // back to the list of tasks
        backToList();
    }

    public void searchTodo() {
        // search works on the list of tasks, so go back to it first
        if (driver.getCurrentUrl().contains("/to-do/")) {
            backToList();
        }
        By searchBox = By.cssSelector("input.o_searchview_input");
        WebElement searchDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(searchBox));
        searchDriver.sendKeys(editedName);
        searchDriver.sendKeys(Keys.ENTER);
        // the search chip shows the name, and the task is still found
        By chip = By.xpath("//*[contains(@class,'o_searchview_facet')]"
                + "[contains(.,'" + editedName + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(chip));
        By myTask = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + editedName + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(myTask));
        // remove the search again
        By removeChip = By.xpath("//*[contains(@class,'o_searchview_facet')]"
                + "[contains(.,'" + editedName + "')]"
                + "//*[contains(@class,'o_facet_remove')]");
        driver.findElement(removeChip).click();
    }

    public void deleteTodo() {
        // a done task is hidden from the Open list, so this test adds a
        // small task of its own and deletes that one
        String deleteName = "Test To-do Delete QA";
        clickNew();
        By titleBox = By.cssSelector("input[placeholder='e.g. Send Invitations']");
        WebElement titleDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(titleBox));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", titleDriver);
        titleDriver.sendKeys(deleteName);
        driver.findElement(By.cssSelector("button.o_kanban_add")).click();
        // the card menu holds Delete
        By myCard = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + deleteName + "')]");
        WebElement cardDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(myCard));
        WebElement menuButton = cardDriver.findElement(
                By.cssSelector("button[title='Dropdown menu']"));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", menuButton);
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
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.invisibilityOfElementLocated(myCard));
    }

    public void clickNew() {
        // the New button opens the small box where we type the task
        By newButton = By.cssSelector(".o-kanban-button-new");
        WebElement newDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(newButton));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", newDriver);
    }

    public void openTask(String name) {
        By myTask = By.xpath("//*[contains(@class,'o_kanban_record')]"
                + "[contains(.,'" + name + "')]");
        WebElement taskDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(myTask));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", taskDriver);
        By form = By.cssSelector(".o_todo_form_view");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(form));
    }

    public void saveTodo(String name) {
        By saveButton = By.cssSelector(".o_form_button_save");
        WebElement saveDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(saveButton));
        saveDriver.click();
        // the name in the breadcrumb shows when the record is saved
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector(".o_last_breadcrumb_item"), name));
    }

    public void backToList() {
        By backLink = By.cssSelector(".o_breadcrumb .o_back_button a");
        WebElement backDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(backLink));
        backDriver.click();
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".o_kanban_renderer")));
    }
}