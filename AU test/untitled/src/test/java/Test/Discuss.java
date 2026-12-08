package Test;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class Discuss {
    WebDriver driver;
    By myMessage = By.cssSelector(".o-selfAuthored .o-mail-Message-richBody");

    //test Case that the discuss link is clickable and navigates to the discuss page
    @Test
    public void goToOdooDiscuss() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--use-fake-ui-for-media-stream");
        options.addArguments("--use-fake-device-for-media-stream");
        driver = new ChromeDriver(options);
        driver.get("https://master.odoo.com/saas_master/demo/");

        discussOdoo();
    }

    //Test case that the user can type and send a message in the message box
    @Test(dependsOnMethods = "goToOdooDiscuss")
    public void sendMessageTest() {
        sendMessageBox();
    }

    @Test(dependsOnMethods = "sendMessageTest")
    public void editMessageTest() {
        editMessage();
    }

    //test Case that the user can add a reaction to his message
    @Test(dependsOnMethods = "editMessageTest")
    public void reactionTest() {
        addReaction();
    }

    //test Case that the user can pin a message and see it in Pinned Messages
    @Test(dependsOnMethods = "reactionTest")
    public void pinMessageTest() {
        pinMessage();
    }

    //test Case that the user can bookmark a message
    @Test(dependsOnMethods = "pinMessageTest")
    public void bookmarkMessageTest() {
        bookmarkMessage();
    }

    //test Case that the user can mark a message as unread
    @Test(dependsOnMethods = "bookmarkMessageTest")
    public void markUnreadTest() {
        markUnread();
    }

    //test Case that Search Messages finds the edited message
    @Test(dependsOnMethods = "markUnreadTest")
    public void searchMessageTest() {
        searchMessages();
    }

    //test Case that the user can delete his own message
    @Test(dependsOnMethods = "searchMessageTest")
    public void deleteMessageTest() {
        deleteMessage();
    }

    //test Case that the user can reply to a message and the quote shows
    @Test(dependsOnMethods = "deleteMessageTest")
    public void replyMessageTest() {
        replyMessage();
    }

    //test Case that Search Conversation filters the chat list
    @Test(dependsOnMethods = "replyMessageTest")
    public void searchConversationTest() {
        searchConversation();
    }

    //test Case that the user can mute and unmute a conversation
    @Test(dependsOnMethods = "searchConversationTest")
    public void muteConversationTest() {
        muteConversation();
    }

    //test Case that the user can start a call in a channel and leave it
    @Test(dependsOnMethods = "muteConversationTest")
    public void startCallTest() {
        startCall();
    }

    //test Case that the user can create a new channel
    @Test(dependsOnMethods = "startCallTest")
    public void newChannelTest() {
        newChannel();
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }

    public void discussOdoo() {By discussLink = By.cssSelector("[href=\"/odoo/discuss\"]");
        WebElement discussDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(discussLink));
        discussDriver.click();
    }

    public void sendMessageBox() {
        By messageBox = By.cssSelector("textarea.o-mail-Composer-input");
        WebElement messageDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(messageBox));
        messageDriver.sendKeys("Hello, this is a test message!");
        messageDriver.sendKeys(Keys.ENTER);
    }

    // right click my message and choose an option from its menu (by name)
    public void messageMenu(By message, String optionName) {
        WebElement messageDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(message));
        Actions actions = new Actions(driver);
        actions.contextClick(messageDriver).perform();
        By option = By.cssSelector("[name=\"" + optionName + "\"]");
        WebElement optionDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(option));
        optionDriver.click();
    }

    public void editMessage() {
        // only my own message (the first message on the page is OdooBot's)
        By myMessage = By.cssSelector(".o-selfAuthored .o-mail-Message-richBody");
        // wait (max 30 seconds) until my sent message is on the page
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        myMessage, "Hello, this is a test message!"));
        // wait until OdooBot answers too, so the page does not move under the click
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector(".o-mail-Thread"), "Not quite"));

        WebElement messageDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(myMessage));
        Actions actions = new Actions(driver);
        actions.contextClick(messageDriver).perform();
        By editOption = By.cssSelector("[data-icon=\"edit\"]");
        WebElement editDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(editOption));
        editDriver.click();
        By editBox = By.cssSelector("[placeholder=\"Message OdooBot…\"]");
        WebElement editDriver2 = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(editBox));
        editDriver2.clear();
        editDriver2.sendKeys("This is an edited message!");
        editDriver2.sendKeys(Keys.ENTER);
    }

    public void addReaction() {
        // wait until the edit is saved, then right click and choose Add a Reaction
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        myMessage, "This is an edited message!"));
        messageMenu(myMessage, "reaction");
        // pick the first emoji in the picker
        By emoji = By.cssSelector(".o-EmojiPicker-content .o-Emoji");
        WebElement emojiDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(emoji));
        emojiDriver.click();
        // the reaction (emoji with a number) shows under my message
        By reaction = By.cssSelector(".o-selfAuthored .o-mail-MessageReaction");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(reaction));
    }

    public void pinMessage() {
        messageMenu(myMessage, "pin");
        // Odoo asks to confirm, the blue button is "Pin Message"
        By confirmPin = By.cssSelector(".modal .btn-primary");
        WebElement confirmDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(confirmPin));
        confirmDriver.click();
        // open Pinned Messages in the chat header and check my message is there
        By pinnedButton = By.cssSelector("[name=\"pinned-messages\"]");
        WebElement pinnedDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(pinnedButton));
        pinnedDriver.click();
        By panel = By.cssSelector(".o-mail-DiscussContent-panelContainer");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        panel, "This is an edited message!"));
        // close the panel again
        driver.findElement(pinnedButton).click();
    }

    public void bookmarkMessage() {
        messageMenu(myMessage, "add-bookmark");
        // a bookmark icon shows next to my message
        By bookmarkIcon = By.cssSelector(".o-selfAuthored [data-icon=\"bookmark\"]");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(bookmarkIcon));
    }

    public void markUnread() {
        messageMenu(myMessage, "set-new-message-separator");
        // the red "NEW" line shows in the chat
        By newLine = By.cssSelector(".o-mail-Thread-newMessage");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(newLine));
    }

    public void searchMessages() {
        // the Search Messages button opens a panel on the right side
        By searchButton = By.cssSelector("[name=\"search-messages\"]");
        WebElement searchDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(searchButton));
        searchDriver.click();
        By searchBox = By.cssSelector(".o-mail-SearchMessageInput input");
        WebElement searchDriver2 = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(searchBox));
        searchDriver2.sendKeys("This is an edited message!");
        // wait (max 30 seconds) until the result list shows my message
        By result = By.cssSelector(".o-mail-SearchMessageResult");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(
                        result, "This is an edited message!"));
        // close the panel again, so the next test works on the chat
        driver.findElement(searchButton).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.invisibilityOfElementLocated(result));
    }

    public void deleteMessage() {
        // right click my own message and choose Delete
        messageMenu(myMessage, "delete");
        // Odoo asks "Are you sure ...", the red Delete button confirms
        By confirmDelete = By.cssSelector(".modal .btn-danger");
        WebElement confirmDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(confirmDelete));
        confirmDriver.click();
        // wait (max 30 seconds) until my message is gone from the page
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.invisibilityOfElementLocated(myMessage));
    }

    public void replyMessage() {
        // my message is deleted, so reply to OdooBot's first message
        By botMessage = By.cssSelector(
                ".o-mail-Message:not(.o-selfAuthored) .o-mail-Message-richBody");
        messageMenu(botMessage, "reply-to");
        By messageBox = By.cssSelector("textarea.o-mail-Composer-input");
        WebElement replyDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(messageBox));
        replyDriver.sendKeys("This is a reply!");
        replyDriver.sendKeys(Keys.ENTER);
        // my reply shows a quote of the message with the name OdooBot
        By quote = By.cssSelector(".o-mail-MessageInReply-author");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.textToBePresentInElementLocated(quote, "OdooBot"));
    }

    public void searchConversation() {
        // the box at the top of the left list (it filters the chats, not messages)
        By searchBox = By.cssSelector("input[placeholder=\"Search Conversation\"]");
        WebElement searchDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(searchBox));
        searchDriver.sendKeys("Marc");
        By marcChat = By.xpath("//button[contains(@class,'o-mail-NotificationItem')]"
                + "[contains(.,'Marc Demo')]");
        By botChat = By.xpath("//button[contains(@class,'o-mail-NotificationItem')]"
                + "[contains(.,'OdooBot')]");
        // Marc stays in the list and OdooBot is hidden
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(marcChat));
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.invisibilityOfElementLocated(botChat));
        // clear the box, OdooBot comes back
        searchDriver.sendKeys(Keys.CONTROL + "a", Keys.BACK_SPACE);
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(botChat));
    }

    public void muteConversation() {
        By bell = By.cssSelector("[name=\"notification-settings\"]");
        WebElement bellDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(bell));
        bellDriver.click();
        By muteForever = By.xpath(
                "//span[normalize-space(.)='Until I turn it back on']");
        WebElement muteDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(muteForever));
        muteDriver.click();
        // open the menu again, now it offers Unmute Conversation
        driver.findElement(bell).click();
        By unmute = By.xpath("//span[normalize-space(.)='Unmute Conversation']");
        WebElement unmuteDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(unmute));
        unmuteDriver.click();
        // check it is unmuted: the menu does not offer Unmute anymore
        driver.findElement(bell).click();
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.invisibilityOfElementLocated(unmute));
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
    }

    public void startCall() {
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        By channelsTab = By.cssSelector(
                "button.o-mail-MessagingMenu-tab[aria-label=\"Channels\"]");
        WebElement tabDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(channelsTab));
        tabDriver.click();
        By generalChannel = By.xpath(
                "//button[contains(@class,'o-mail-NotificationItem')]"
                        + "[starts-with(normalize-space(.), 'General')]");
        WebElement channelDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(generalChannel));
        channelDriver.click();
        By startCall = By.cssSelector("button[name=\"call\"]");
        WebElement callDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(startCall));
        callDriver.click();
        By disconnect = By.cssSelector("button[name=\"disconnect\"]");
        // if the call did not open in 15 seconds, click Start Call again
        if (!appearsIn(disconnect, 15)) {
            callDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.elementToBeClickable(startCall));
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();", callDriver);
        }
        WebElement leaveDriver = new WebDriverWait(driver, Duration.ofSeconds(60))
                .until(ExpectedConditions.presenceOfElementLocated(disconnect));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", leaveDriver);
        new WebDriverWait(driver, Duration.ofSeconds(60)).until(
                ExpectedConditions.invisibilityOfElementLocated(disconnect));
    }
public boolean appearsIn(By locator, int seconds) {
    try {
        new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .until(ExpectedConditions.presenceOfElementLocated(locator));
        return true;
    } catch (TimeoutException e) {
        return false;
    }
}

    public void newChannel() {
        // we are on the Channels tab: the New channel button opens the channels page
        By newChannelButton = By.cssSelector("button[title=\"New channel\"]");
        WebElement buttonDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(newChannelButton));
        buttonDriver.click();
        // there the New button opens the form of a new channel
        By newButton = By.xpath("//button[normalize-space(.)='New']");
        WebElement newDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(newButton));
        newDriver.click();
        By nameBox = By.cssSelector("input[placeholder=\"e.g. support\"]");
        WebElement nameDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(nameBox));
        nameDriver.sendKeys("Test Channel");
        By saveButton = By.cssSelector(".o_form_button_save");
        WebElement saveDriver = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(saveButton));
        saveDriver.click();
        // after saving, the Save button is gone and the name is kept
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.invisibilityOfElementLocated(saveButton));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                ExpectedConditions.attributeToBe(nameBox, "value", "Test Channel"));
    }
}