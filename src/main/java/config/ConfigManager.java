package config;

import java.io.InputStream;
import java.util.Properties;

public final class ConfigManager {

    private static final Properties ENV_PROPS = new Properties();
    private static final Properties GLOBAL_PROPS = new Properties();
    private static final Properties SECRETS_PROPS = new Properties();
    private static final String ACTIVE_ENV;

    static {
        loadStream("configs/env.properties", GLOBAL_PROPS);
        loadStream("configs/secrets.properties", SECRETS_PROPS);

        String resolvedEnv = firstNonBlank(
                System.getProperty("env"),
                System.getenv("TEST_ENV"),
                GLOBAL_PROPS.getProperty("env"),
                "qa"
        ).toLowerCase();

        ACTIVE_ENV = resolvedEnv;
        loadStream("configs/" + ACTIVE_ENV + ".properties", ENV_PROPS);
    }

    private ConfigManager() {}

    public static String getActiveEnv() {
        return ACTIVE_ENV;
    }

    public static String get(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) return sysProp.trim();

        String envVar = System.getenv(key.toUpperCase());
        if (envVar != null && !envVar.isBlank()) return envVar.trim();

        String secretVal = SECRETS_PROPS.getProperty(key);
        if (secretVal != null && !secretVal.isBlank()) return secretVal.trim();

        String envVal = ENV_PROPS.getProperty(key);
        if (envVal != null && !envVal.isBlank()) return envVal.trim();

        String globalVal = GLOBAL_PROPS.getProperty(key);
        return (globalVal != null && !globalVal.isBlank()) ? globalVal.trim() : null;
    }

    private static void loadStream(String path, Properties target) {
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(path)) {
            if (in != null) target.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config resource: " + path, e);
        }
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v.trim();
        }
        return "";
    }
}
