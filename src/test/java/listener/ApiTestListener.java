package listener;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import reports.ExtentManager;

public class ApiTestListener implements ITestListener {
    private static final ThreadLocal<ExtentTest> TEST_NODE = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + " :: " + result.getMethod().getMethodName();
        TEST_NODE.set(ExtentManager.getInstance().createTest(name));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TEST_NODE.get().log(Status.PASS, "Passed (" + (result.getEndMillis() - result.getStartMillis()) + " ms)");
        TEST_NODE.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        TEST_NODE.get().log(Status.FAIL, result.getThrowable());
        TEST_NODE.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        TEST_NODE.get().log(Status.SKIP, "Skipped");
        TEST_NODE.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
    }
}