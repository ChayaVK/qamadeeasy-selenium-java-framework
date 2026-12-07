package com.qamadeeasy.config;

import com.qamadeeasy.constants.FrameworkConstants;
import com.qamadeeasy.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads settings. For every key, the first place that has a value wins:
 * 1. a system property      (mvn test -Dbrowser=firefox)
 * 2. an environment variable (BROWSER=firefox, or BASE_URL for baseUrl)
 * 3. the environment file    (config/qa.properties, picked by env=qa)
 * 4. the default file        (config/config.properties)
 */
public final class ConfigReader {

    private static final Logger LOG = LogManager.getLogger(ConfigReader.class);
    private static final Properties DEFAULTS = load(FrameworkConstants.DEFAULT_CONFIG, true);
    private static final String ENV = readEnvName();
    private static final Properties ENV_FILE = load(FrameworkConstants.CONFIG_FOLDER + ENV + ".properties", true);

    private ConfigReader() {
    }

    // #region get
    public static String get(String key) {
        String value = System.getProperty(key);                        // 1. -Dkey=value
        if (isBlank(value)) value = System.getenv(toEnvName(key));    // 2. KEY_NAME=value
        if (isBlank(value)) value = ENV_FILE.getProperty(key);        // 3. qa.properties
        if (isBlank(value)) value = DEFAULTS.getProperty(key);        // 4. config.properties
        if (isBlank(value)) {
            throw new FrameworkException("No value for '" + key + "' in -D options, environment variables, "
                    + ENV + ".properties or config.properties");
        }
        return value.trim();
    }
    // #endregion

    public static String get(String key, String defaultValue) {
        try {
            return get(key);
        } catch (FrameworkException e) {
            return defaultValue;
        }
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String env() {
        return ENV;
    }

    // baseUrl -> BASE_URL, explicitWait -> EXPLICIT_WAIT
    private static String toEnvName(String key) {
        return key.replaceAll("([a-z])([A-Z])", "$1_$2").replace('.', '_').toUpperCase();
    }

    private static String readEnvName() {
        String env = System.getProperty("env");
        if (isBlank(env)) env = System.getenv("ENV");
        if (isBlank(env)) env = DEFAULTS.getProperty("env", "qa");
        LOG.info("Test environment: {}", env);
        return env.trim();
    }

    private static Properties load(String resource, boolean required) {
        Properties props = new Properties();
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                if (required) throw new FrameworkException("Config file not found on the classpath: " + resource);
                return props;
            }
            props.load(in);
        } catch (IOException e) {
            throw new FrameworkException("Could not read " + resource, e);
        }
        return props;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
