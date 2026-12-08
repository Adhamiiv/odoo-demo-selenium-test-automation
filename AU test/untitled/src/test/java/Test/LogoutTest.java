package Test;

import TopBarPage.TopBarPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LogoutTest {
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
    public void logoutFromUserMenu(){
        topBarPage.openUserMenu();
        Assert.assertTrue(topBarPage.isLogoutDisplayed(),
                "Log out is not visible in the user menu");
        topBarPage.clickLogout();
        topBarPage.waitForLoginPage();
        Assert.assertTrue(topBarPage.isLoginPageDisplayed(),
                "the login page is not shown after Log out");
        Assert.assertFalse(topBarPage.isTopBarDisplayed(),
            "the top bar is still visible after Log out");
    }
    @AfterMethod
    public void teardown() {
        driver.quit();
    }

}