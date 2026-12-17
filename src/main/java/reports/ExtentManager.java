package reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import config.ConfigManager;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ExtentManager {
    private static ExtentReports extent;
    private ExtentManager() {}

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            try {
                Path reportDir = Path.of("reports");
                Files.createDirectories(reportDir);
                ExtentSparkReporter spark = new ExtentSparkReporter(reportDir.resolve("ApiTestReport.html").toString());
                spark.config().setTheme(Theme.DARK);
                spark.config().setDocumentTitle("Enterprise API & Contract Automation Report");
                spark.config().setReportName("REST Assured Microservice Verification");
                extent = new ExtentReports();
                extent.attachReporter(spark);
                extent.setSystemInfo("Environment", ConfigManager.getActiveEnv().toUpperCase());
                extent.setSystemInfo("Base URL", ConfigManager.get("baseUrl"));
                extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize ExtentReports", e);
            }
        }
        return extent;
    }

    public static synchronized void flush() {
        if (extent != null) extent.flush();
    }
}