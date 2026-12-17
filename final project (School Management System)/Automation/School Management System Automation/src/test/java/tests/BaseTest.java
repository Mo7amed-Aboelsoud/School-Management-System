package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

// Shared base class. Written by: Mohamed Aboelsoud (team lead)
// A new browser is opened for every test and closed after it, so no session is shared between scenarios.
// Scenarios that use several roles log in again with LoginPage.open(), which deletes the cookies first.
public class BaseTest {
    protected WebDriver driver;

    // used by the report listener to take a screenshot when a test fails
    public WebDriver getDriver(){
        return driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(){
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(){
        if (driver != null) {
            driver.quit();
        }
    }
}
