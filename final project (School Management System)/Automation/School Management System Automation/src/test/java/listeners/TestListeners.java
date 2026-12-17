package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import tests.BaseTest;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

// Report listener. Written by: Mohamed Aboelsoud (team lead)
// Result report: test-output/ResultsReport.html. A failed test also gets a screenshot in test-output/screenshots/.
public class TestListeners implements ITestListener {

    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    public void onStart(ITestContext context) {
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter("test-output/ResultsReport.html");
        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
    }

    public void onTestStart(ITestResult result) {
        ExtentTest extentTest = extent.createTest(result.getMethod().getMethodName());
        test.set(extentTest);
    }

    public void onTestSuccess(ITestResult result) {
        test.get().log(Status.PASS, "Test Passed Successfully!");
    }

    public void onTestFailure(ITestResult result) {
        test.get().log(Status.FAIL, "Test Failed!");
        test.get().log(Status.FAIL, result.getThrowable());
        takeScreenshot(result);
    }

    public void onTestSkipped(ITestResult result) {
        test.get().log(Status.SKIP, "Test Skipped!");
    }

    public void onFinish(ITestContext context) {
        extent.flush();
    }

    private void takeScreenshot(ITestResult result) {
        try {
            Object instance = result.getInstance();
            if (!(instance instanceof BaseTest)) {
                return;
            }
            WebDriver driver = ((BaseTest) instance).getDriver();
            if (driver == null) {
                return;
            }
            File shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path folder = Paths.get("test-output", "screenshots");
            Files.createDirectories(folder);
            Path target = folder.resolve(result.getMethod().getMethodName() + ".png");
            Files.copy(shot.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            test.get().addScreenCaptureFromPath("screenshots/" + target.getFileName());
        } catch (Exception e) {
            test.get().log(Status.WARNING, "Could not take a screenshot: " + e.getMessage());
        }
    }
}
