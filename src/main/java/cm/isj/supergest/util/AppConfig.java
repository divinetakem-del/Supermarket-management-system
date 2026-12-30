package cm.isj.supergest.util;

import cm.isj.supergest.exception.ConfigurationException;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Reads the database settings from a file that is never committed to Git. */
public record AppConfig(String url, String user, String password) {

    public static final Path DEFAULT_FILE = Path.of("config", "database.properties");

    public static AppConfig load(Path file) {
        if (!Files.isRegularFile(file)) {
            throw new ConfigurationException("Configuration file not found: " + file.toAbsolutePath()
                    + "\nCopy " + file.getFileName() + ".example to " + file.getFileName()
                    + " and fill in your MySQL user and password.");
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        } catch (IOException e) {
            throw new ConfigurationException("Cannot read " + file + ": " + e.getMessage());
        }
        return new AppConfig(required(properties, "db.url"), required(properties, "db.user"),
                required(properties, "db.password"));
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Missing value for " + key + " in the configuration file.");
        }
        return value.trim();
    }

    /** Hides the password if the object is ever printed. */
    @Override
    public String toString() {
        return "AppConfig[url=" + url + ", user=" + user + "]";
    }
}
