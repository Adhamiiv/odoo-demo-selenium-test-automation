package Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import TopBarPage.TopBarPage;
public class CompanyTest {
    WebDriver driver;
    TopBarPage topBarPage;
    @BeforeMethod
    public void setup()
    {

        driver = new EdgeDriver();
        driver.manage().window().maximize();
         driver.get("https://master.odoo.com/saas_master/demo/");
            topBarPage = new TopBarPage(driver);
           topBarPage.waitForBackOffice();
    }
    @Test
    public void changeCompanyToMyUsCompany(){
        Assert.assertEquals(topBarPage.getCompanyNameInTopBar(),
                "Demo Company",
                "the company in the top bar is not Demo Company at the start");
        topBarPage.openCompanyMenu();
        Assert.assertTrue(topBarPage.isCompanyListed("Demo Company"), "Demo Company is not listed");
        Assert.assertTrue(topBarPage.isCompanyListed("My US Company"), "My US Company is not listed");
        Assert.assertTrue(topBarPage.isCompanyListed("My Company (Chicago)"),
                "My Company (Chicago) is not listed");
        topBarPage.switchToCompany("My US Company");
        Assert.assertEquals(topBarPage.getCompanyNameInTopBar(),
                "My US Company",
                "the company in the top bar did not change to My US Company");
    }
    @Test
    public void changeCompanyBackToDemoCompany(){
        topBarPage.switchToCompany("My US Company");
        Assert.assertEquals(topBarPage.getCompanyNameInTopBar(),
                "My US Company",
                "the company in the top bar did not change to My US Company");
        topBarPage.switchToCompany("Demo Company");
        Assert.assertEquals(topBarPage.getCompanyNameInTopBar(),
                "Demo Company",
                "the company in the top bar did not change back to Demo Company");
    }    @AfterMethod
    public void teardown()
    {
        driver.quit();
    }
}

