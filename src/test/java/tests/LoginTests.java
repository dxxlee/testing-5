package tests;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import org.apache.logging.log4j.*;

import java.time.Duration;

@Listeners(utils.ExtentTestNGListener.class)
public class LoginTests {

    public WebDriver driver;
    private static final Logger logger = LogManager.getLogger(LoginTests.class);

    @BeforeSuite
    public void beforeSuite() {
        logger.info("Test Suite Started");
    }

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://the-internet.herokuapp.com/login");
        logger.info("Opened login page");
    }

    @Test(priority = 1)
    public void testLoginSuccess() {
        logger.info("Starting valid login test");

        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        String message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        ).getText();

        Assert.assertTrue(message.contains("You logged into a secure area"));
        logger.info("Valid login successful");
    }

    @Test(priority = 2)
    public void testLoginFailure() {
        logger.info("Starting invalid login test");

        driver.findElement(By.id("username")).sendKeys("wrong");
        driver.findElement(By.id("password")).sendKeys("wrong");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        String message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        ).getText();

        Assert.assertTrue(message.contains("invalid"));
        logger.info("Invalid login handled correctly");
    }

    @AfterMethod
    public void tearDown() {
        driver.quit();
        logger.info("Browser closed");
    }

    @AfterSuite
    public void afterSuite() {
        logger.info("Test Suite Finished");
    }
}
