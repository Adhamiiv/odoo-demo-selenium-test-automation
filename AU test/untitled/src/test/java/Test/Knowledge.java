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
import java.util.List;

import java.time.Duration;

public class Knowledge {
    WebDriver driver;
    String articleName = "Test Article QA";
    String articleText = "This article was created by an automated test.";

    // test case that the Knowledge app opens from the main menu
    @Test
    public void goToOdooKnowledge() {
        // a fixed window size keeps every button in the same place
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        driver = new ChromeDriver(options);
        driver.get("https://master.odoo.com/saas_master/demo/");

        knowledgeOdoo();
    }

    // test case that the user can create a new article
    @Test(dependsOnMethods = "goToOdooKnowledge")
    public void createArticleTest() {
        createArticle();
    }

    // test case that the user can write text inside the article
    @Test(dependsOnMethods = "createArticleTest")
    public void writeArticleTest() {
        writeArticle();
    }

    // test case that the user can add the article to his favorites
    @Test(dependsOnMethods = "writeArticleTest")
    public void favoriteArticleTest() {
        favoriteArticle();
    }

    // test case that the article can be opened again from the list
    @Test(dependsOnMethods = "favoriteArticleTest")
    public void openArticleTest() {
        openArticle();
    }

    // test case that the user can move his article to the trash
    @Test(dependsOnMethods = "openArticleTest")
    public void deleteArticleTest() {
        deleteArticle();
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }

    public void knowledgeOdoo() {
        By knowledgeLink = By.cssSelector("[href=\"/odoo/knowledge\"]");
        WebElement linkDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(knowledgeLink));
        linkDriver.click();
        // the New article button appears only when the page is ready
        By newArticle = By.cssSelector(".o_knowledge_create_article");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(newArticle));
    }

    public void createArticle() {
        driver.findElement(By.cssSelector(".o_knowledge_create_article")).click();
        // the header box is reused, wait until it shows the new empty article
        By titleBox = By.cssSelector("input[placeholder='Untitled']");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
                "".equals(d.findElement(titleBox).getDomProperty("value")));
        WebElement titleDriver = driver.findElement(titleBox);
        // the placeholder panel can cover the title box, click it with JS
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", titleDriver);
        titleDriver.sendKeys(articleName);
        // TAB leaves the title box, so Odoo takes the new name
        titleDriver.sendKeys(Keys.TAB);
        saveArticle();
        // reload, then open the article again from the list on the left
        driver.navigate().refresh();
        By articleLink = articleLink();
        WebElement linkDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(articleLink));
        linkDriver.click();
        // the article is open with the title we gave it
        WebElement titleAgain = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(titleBox));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.attributeToBe(titleAgain, "value", articleName));
    }

    public void writeArticle() {
        // the text of the article goes into the big editor box
        By body = By.cssSelector(".note-editable.odoo-editor-editable");
        WebElement bodyDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(body));
        bodyDriver.click();
        bodyDriver.sendKeys(articleText);
        saveArticle();
        // reload, so we check the text that was saved on the server
        driver.navigate().refresh();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(body, articleText));
    }

    public void favoriteArticle() {
        By favorite = By.cssSelector(".o_knowledge_toggle_favorite");
        WebElement favoriteDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(favorite));
        favoriteDriver.click();
        // the button changes to "Remove from favorites"
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.attributeToBe(favorite, "title",
                        "Remove from favorites"));
    }

    public void openArticle() {
        // open another article first, then come back to ours
        By otherArticle = By.xpath("//a[contains(@class,'o_article_name')]"
                + "[contains(.,'Helpdesk FAQ')]");
        WebElement otherDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(otherArticle));
        otherDriver.click();
        // the title box keeps the old name for a moment, so wait until it
        // shows the other article before we go back to ours
        By titleBox = By.cssSelector("input[placeholder='Untitled']");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
                "Helpdesk FAQ".equals(
                        d.findElement(titleBox).getDomProperty("value")));
        openOurArticle();
    }

    public void openOurArticle() {
        // our name can show twice in the list and the title box can still
        // hold the old name, so click our article until the editor shows
        // the text we wrote in it
        By articleLink = articleLink();
        By body = By.cssSelector(".note-editable.odoo-editor-editable");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> {
            List<WebElement> links = d.findElements(articleLink);
            if (!links.isEmpty()) {
                links.get(links.size() - 1).click();
            }
            return !d.findElements(body).isEmpty()
                    && d.findElement(body).getText().contains(articleText);
        });
    }

    public void saveArticle() {
        // Knowledge saves by itself, and the save icon is covered by the
        // status bar, so we click it with JavaScript
        By saveButton = By.cssSelector(".o_form_button_save");
        WebElement saveDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(saveButton));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", saveDriver);
    }

    public void deleteArticle() {
        // the trash works on the open article, so open ours once more, so a
        // slow page cannot make us delete the article we opened before
        openOurArticle();
        // Move to Trash is in the "More actions" menu of the article
        By moreButton = By.cssSelector("button[title='More actions']");
        WebElement moreDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(moreButton));
        moreDriver.click();
        By trashItem = By.xpath("//*[contains(@class,'dropdown-item')]"
                + "[normalize-space(.)='Move to Trash']");
        WebElement trashDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(trashItem));
        trashDriver.click();
        // the article is gone from the list on the left
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.invisibilityOfElementLocated(articleLink()));
    }


    public By articleLink() {
        // exact name, so a longer name that contains ours does not match
        return By.xpath("//a[contains(@class,'o_article_name')]"
                + "[normalize-space(.)='" + articleName + "']");
    }
}