package Test;

import TopBarPage.TopBarPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
public class TopBarMenuTest {
    // Var
    WebDriver driver;
    TopBarPage topBarPage;

    // Config
    @BeforeMethod
    public void setup() {
        driver = new EdgeDriver();
        driver.manage().window().maximize();
        // the demo link builds a fresh demo database and logs in as admin by itself
        driver.get("https://master.odoo.com/saas_master/demo/");
        topBarPage = new TopBarPage(driver);
        topBarPage.waitForBackOffice();
    }


    @Test
    public void openMessagesPanel() {
        topBarPage.openMessagesPanel();
        Assert.assertTrue(topBarPage.isMessagesPanelDisplayed(),
                "the messages panel is not visible");
        Assert.assertTrue(topBarPage.getMessagesPanelText().contains("Chats"),
                "the messages panel does not show the Chats tab");
        topBarPage.closeMessagesPanel();
        Assert.assertFalse(topBarPage.isMessagesPanelDisplayed(),
                "the messages panel did not close");
    }


    @Test
    public void openActivitiesPanel() {
        topBarPage.openActivitiesPanel();
        Assert.assertTrue(topBarPage.isActivitiesPanelDisplayed(),
                "the activities panel is not visible");
        Assert.assertTrue(topBarPage.getActivitiesPanelText().contains("Late"),
                "the activities panel does not show the Late counter");
        topBarPage.closeActivitiesPanel();
        Assert.assertFalse(topBarPage.isActivitiesPanelDisplayed(),
                "the activities panel did not close");
    }


    @Test
    public void openAskAiPanel() {
        topBarPage.openAiPanel();
        Assert.assertTrue(topBarPage.isAiPanelDisplayed(),
                "the Ask AI panel is not visible");
        Assert.assertTrue(topBarPage.getAiPanelText().contains("Odoo AI"),
                "the Ask AI panel does not show the Odoo AI chat");
        topBarPage.closeAiPanel();
        Assert.assertFalse(topBarPage.isAiPanelDisplayed(),
                "the Ask AI panel did not close");
    }


    @Test
    public void openShortcutsFromUserMenu() {
        topBarPage.openUserMenu();
        Assert.assertTrue(topBarPage.isLogoutDisplayed(), "the user menu did not open");
        topBarPage.openShortcuts();
        Assert.assertTrue(topBarPage.isShortcutsWindowDisplayed(),
                "the shortcuts window is not visible");
        Assert.assertEquals(topBarPage.getShortcutsSearchPlaceholder(),
                "Search for a command...", "the shortcuts search box is wrong");
        Assert.assertTrue(topBarPage.getShortcutsText().contains("ALT"),
                "the shortcuts window does not show any hotkey");
        topBarPage.closeShortcuts();
        Assert.assertFalse(topBarPage.isShortcutsWindowDisplayed(),
                "the shortcuts window did not close");
    }


    @Test
    public void openMyPreferencesFromUserMenu() {
        topBarPage.openMyPreferences();
        Assert.assertTrue(topBarPage.isPreferencesDialogDisplayed(),
                "the preferences dialog is not visible");
        Assert.assertEquals(topBarPage.getPreferencesDialogTitle(),
                "Change my Preferences", "the preferences dialog title is wrong");
        Assert.assertTrue(topBarPage.getPreferencesDialogText()
                        .contains("Update Preferences"),
                "the preferences dialog does not show the Update Preferences button");
        topBarPage.closePreferencesDialog();
        Assert.assertFalse(topBarPage.isPreferencesDialogDisplayed(),
                "the preferences dialog did not close");
    }


    @Test
    public void closeCompanyMenu() {
        topBarPage.openCompanyMenu();
        Assert.assertTrue(topBarPage.isCompanyMenuDisplayed(),
                "the company switcher did not open");
        topBarPage.closeCompanyMenuWithEscape();
        Assert.assertFalse(topBarPage.isCompanyMenuDisplayed(),
                "Escape did not close the company switcher");
        topBarPage.openCompanyMenu();
        Assert.assertTrue(topBarPage.isCompanyMenuDisplayed(),
                "the company switcher did not open the second time");
        topBarPage.closeCompanyMenuByOutsideClick();
        Assert.assertFalse(topBarPage.isCompanyMenuDisplayed(),
                "clicking outside did not close the company switcher");
        Assert.assertEquals(topBarPage.getCompanyNameInTopBar(), "Demo Company",
                "the company in the top bar changed");
    }


    @Test
    public void searchWrongCompanyNameShowsNothing() {
        topBarPage.openCompanyMenu();
        Assert.assertTrue(topBarPage.isCompanyListed("Demo Company"),
                "Demo Company is not listed");
        topBarPage.typeInCompanySearch("zzz");
        topBarPage.waitForVisibleCompanyCount(0);
        Assert.assertEquals(topBarPage.getVisibleCompanyCount(), 0,
                "the company switcher still lists companies for zzz");
        Assert.assertFalse(topBarPage.isCompanyListed("Demo Company"),
                "Demo Company is still listed for zzz");
        topBarPage.clearCompanySearch();
        topBarPage.waitForCompanyList();
        Assert.assertTrue(topBarPage.isCompanyListed("Demo Company"),
                "the companies did not come back after clearing the search");
    }

    @Test
    public void closeUserMenuByOutsideClick() {
        topBarPage.openUserMenu();
        Assert.assertTrue(topBarPage.isLogoutDisplayed(), "the user menu did not open");
        topBarPage.closeUserMenuByOutsideClick();
        Assert.assertFalse(topBarPage.isLogoutDisplayed(),
                "clicking outside did not close the user menu");
        Assert.assertFalse(topBarPage.isUserMenuDisplayed(),
                "the user menu is still visible after clicking outside");
    }


    @Test
    public void doNotDisturbStatusStaysAfterReopen() {
        topBarPage.changeStatus("Do Not Disturb");
        topBarPage.waitForUserStatusTitle("User is busy");
        Assert.assertTrue(topBarPage.isUserStatusRed(),
                "the status dot is not red after Do Not Disturb");
        topBarPage.closeUserMenuByOutsideClick();
        Assert.assertEquals(topBarPage.getUserStatusTitle(), "User is busy",
                "the status dot is not User is busy after closing the menu");
        topBarPage.openUserMenu();
        Assert.assertEquals(topBarPage.getStatusInUserMenu(), "Do Not Disturb",
                "the user menu does not show Do Not Disturb after reopening");
        Assert.assertTrue(topBarPage.isUserStatusRed(),
                "the status dot is not red after reopening the menu");
        topBarPage.openStatusSubMenu();
        Assert.assertEquals(topBarPage.getActiveStatus(), "Do Not Disturb",
                "the check mark is not on Do Not Disturb");
    }

    @AfterMethod
    public void teardown() {
        driver.quit();
    }
}
