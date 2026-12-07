package com.qamadeeasy.driver;

import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.constants.FrameworkConstants;
import com.qamadeeasy.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

/** Builds a ready-to-use WebDriver: the right browser, options, size and timeouts, local or on Selenium Grid. */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    // #region create
    public static WebDriver createDriver(BrowserType browser) {
        boolean headless = ConfigReader.getBoolean("headless");
        boolean remote = ConfigReader.getBoolean("remote");
        MutableCapabilities options = switch (browser) {
            case CHROME -> chromeOptions(headless);
            case FIREFOX -> firefoxOptions(headless);
            case EDGE -> edgeOptions(headless);
        };

        WebDriver driver = remote ? remoteDriver(options) : localDriver(browser, options);

        if (!headless) {
            // headless browsers get their size from a start-up argument (see the options methods)
            driver.manage().window().setSize(new Dimension(width(), height()));
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("pageLoadTimeout")));
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);       // we use explicit waits only

        Capabilities caps = ((RemoteWebDriver) driver).getCapabilities();
        LOG.info("Started {} {} ({}, {})", caps.getBrowserName(), caps.getBrowserVersion(),
                remote ? "on Selenium Grid" : "local", headless ? "headless" : "with a window");
        return driver;
    }
    // #endregion

    // #region local
    private static WebDriver localDriver(BrowserType browser, MutableCapabilities options) {
        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
        };
    }

    private static WebDriver remoteDriver(MutableCapabilities options) {
        String gridUrl = ConfigReader.get("gridUrl");
        GridStatus.waitUntilReady(gridUrl);
        try {
            RemoteWebDriver driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
            driver.setFileDetector(new LocalFileDetector());              // lets uploads send local files to the Grid
            return driver;
        } catch (MalformedURLException e) {
            throw new FrameworkException("Bad gridUrl: " + gridUrl, e);
        }
    }
    // #endregion

    // #region options
    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) options.addArguments("--headless=new", "--window-size=" + width() + "," + height());
        options.addArguments("--disable-notifications", "--disable-search-engine-choice-screen");
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", downloadsFolder(),
                "download.prompt_for_download", false,
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) options.addArguments("-headless", "--width=" + width(), "--height=" + height());
        options.addPreference("browser.download.folderList", 2);
        options.addPreference("browser.download.dir", downloadsFolder());
        options.addPreference("browser.helperApps.neverAsk.saveToDisk", "application/pdf,text/csv");
        options.addPreference("pdfjs.disabled", true);
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) options.addArguments("--headless=new", "--window-size=" + width() + "," + height());
        options.addArguments("--disable-notifications");
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", downloadsFolder(),
                "download.prompt_for_download", false));
        return options;
    }
    // #endregion

    private static int width() {
        return ConfigReader.getInt("windowWidth");
    }

    private static int height() {
        return ConfigReader.getInt("windowHeight");
    }

    private static String downloadsFolder() {
        try {
            Path folder = Files.createDirectories(FrameworkConstants.DOWNLOADS_FOLDER.toAbsolutePath());
            return folder.toString();
        } catch (java.io.IOException e) {
            throw new FrameworkException("Could not create the downloads folder", e);
        }
    }
}
