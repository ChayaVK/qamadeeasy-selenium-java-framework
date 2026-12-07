package com.qamadeeasy.constants;

import java.nio.file.Path;

/** Fixed values used across the framework. Settings that change per run live in config files instead. */
public final class FrameworkConstants {

    private FrameworkConstants() {
        // only constants here, no objects
    }

    public static final String CONFIG_FOLDER = "config/";
    public static final String DEFAULT_CONFIG = CONFIG_FOLDER + "config.properties";

    public static final String TEST_DATA_FOLDER = "testdata/";
    public static final String USERS_JSON = TEST_DATA_FOLDER + "users.json";
    public static final String SEARCH_JSON = TEST_DATA_FOLDER + "search-data.json";
    public static final String LOGIN_EXCEL = TEST_DATA_FOLDER + "login-data.xlsx";

    public static final Path REPORTS_FOLDER = Path.of("target", "reports");
    public static final Path EXTENT_REPORT = REPORTS_FOLDER.resolve("extent-report.html");
    public static final Path SCREENSHOTS_FOLDER = REPORTS_FOLDER.resolve("screenshots");
    public static final Path DOWNLOADS_FOLDER = Path.of("target", "downloads");
}
