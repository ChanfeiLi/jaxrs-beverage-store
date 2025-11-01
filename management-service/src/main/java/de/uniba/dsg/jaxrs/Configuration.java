package de.uniba.dsg.jaxrs;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;
import java.util.logging.Level;

public class Configuration {
    private static final Logger LOGGER = Logger.getLogger(Configuration.class.getName());

    public static Properties loadProperties() {
        try (InputStream stream = Configuration.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties properties = new Properties();
            if (stream == null) {
                LOGGER.severe("config.properties not found. Ensure it's in src/main/resources/");
                return null;
            }
            properties.load(stream);
            return properties;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Cannot load configuration file: " + e.getMessage(), e);
            return null;
        }
    }
}