package Test;
import TopBarPage.TopBarPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class UserStatusTest {
    WebDriver driver;
    TopBarPage topBarPage;
    @BeforeMethod    public void setup(){
        driver = new EdgeDriver();
        driver.manage().window().maximize();
         driver.get("https://master.odoo.com/saas_master/demo/");
          topBarPage = new TopBarPage(driver);
          topBarPage.waitForBackOffice();
    }

    @Test
    public void changeStatusToAway(){
        topBarPage.openUserMenu();
        topBarPage.openStatusSubMenu();
        Assert.assertTrue(topBarPage.isStatusOptionDisplayed("Away"), "Away option is not visible");
        topBarPage.changeStatus("Away");
        topBarPage.waitForUserStatusTitle("User is idle");
        topBarPage.openUserMenu();
        Assert.assertEquals(topBarPage.getStatusInUserMenu(), "Away", "the status in the user menu is not Away");
    }


    @Test
    public void changeStatusToDoNotDisturb(){
        topBarPage.openUserMenu();
        topBarPage.openStatusSubMenu();
        Assert.assertEquals(topBarPage.getDoNotDisturbNote(),
                "You will not receive any notifications",
                "Do Not Disturb note is wrong");
        topBarPage.changeStatus("Do Not Disturb");
        topBarPage.waitForUserStatusTitle("User is busy");
        topBarPage.openUserMenu();
        Assert.assertEquals(topBarPage.getStatusInUserMenu(), "Do Not Disturb",
            "the status in the user menu is not Do Not Disturb");
    }

    @Test
    public void changeStatusToOffline(){
        topBarPage.openUserMenu();
        topBarPage.openStatusSubMenu();
        Assert.assertTrue(topBarPage.isStatusOptionDisplayed("Offline"),
                "Offline option is not visible");
        topBarPage.changeStatus("Offline");
        topBarPage.waitForUserStatusTitle("User is offline");
        topBarPage.openUserMenu();
        Assert.assertEquals(topBarPage.getStatusInUserMenu(), "Offline",
                "the status in the user menu is not Offline");
    }
    @Test
    public void changeStatusBackToOnline(){
        topBarPage.changeStatus("Away");

        topBarPage.waitForUserStatusTitle("User is idle");
        topBarPage.changeStatus("Online");
        topBarPage.waitForUserStatusTitle("User is online");
        topBarPage.openUserMenu();
        topBarPage.openStatusSubMenu();
        Assert.assertEquals(topBarPage.getActiveStatus(), "Online",
                "the check mark is not on Online");    }
    @AfterMethod
    public void teardown()
    {
        driver.quit();
    }
}

