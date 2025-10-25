package com.ebg.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Simple configuration loader reading from application.properties on classpath.
 */
public final class Config {
    private static final String PROPS_PATH = "/application.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getResourceAsStream(PROPS_PATH)) {
            if (in != null) {
                PROPS.load(in);
            } else {
                throw new IllegalStateException("Missing application.properties on classpath: " + PROPS_PATH);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Config() { }

    public static String get(String key) {
        return PROPS.getProperty(key);
    }

    public static String getOrDefault(String key, String def) {
        return PROPS.getProperty(key, def);
    }
}


