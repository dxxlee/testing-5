package utils;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.*;
import org.testng.*;

import java.io.File;
import java.nio.file.Files;

public class ExtentTestNGListener implements ITestListener {

    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        ExtentSparkReporter reporter = new ExtentSparkReporter("extent-report.html");
        extent = new ExtentReports();
        extent.attachReporter(reporter);
    }

    @Override
    public void onTestStart(ITestResult result) {
        test.set(extent.createTest(result.getMethod().getMethodName()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        test.get().pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Object currentClass = result.getInstance();
        WebDriver driver = ((tests.LoginTests) currentClass).driver;

        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = new File("screenshots/" + result.getMethod().getMethodName() + ".png");
            dest.getParentFile().mkdirs();
            Files.copy(screenshot.toPath(), dest.toPath());
            test.get().fail(result.getThrowable())
                    .addScreenCaptureFromPath(dest.getPath());
        } catch (Exception e) {
            test.get().fail("Screenshot failed");
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
    }
}
