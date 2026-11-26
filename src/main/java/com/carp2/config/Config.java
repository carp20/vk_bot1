package com.carp2.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) throw new IllegalStateException("config.properties not found in resources");
            PROPS.load(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Config() {}

    public static String accessToken() {
        return PROPS.getProperty("access_token");
    }

    public static long reportTargetVkId() {
        return Long.parseLong(PROPS.getProperty("report_target_vk_id", "0"));
    }

    public static String dbUrl() {
        return PROPS.getProperty("db_url", "jdbc:sqlite:myapp.db");
    }

    public static String reportDir() {
        return PROPS.getProperty("report_dir", "reports");
    }

    public static long ownerVkId() {
        return Long.parseLong(PROPS.getProperty("owner_vk_id", "0"));
    }
}