package com.club.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public final class AppLog {
    private static final Logger LOGGER = Logger.getLogger("com.club");
    private static boolean initialized;

    private AppLog() {
    }

    public static synchronized void init(String logDirectory) {
        if (initialized) {
            return;
        }
        try {
            Path directory = Path.of(logDirectory);
            Files.createDirectories(directory);
            FileHandler handler = new FileHandler(directory.resolve("app-%g.log").toString(), 5_000_000, 5, true);
            handler.setEncoding("UTF-8");
            handler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(handler);
            LOGGER.setLevel(Level.INFO);
            initialized = true;
        } catch (IOException exception) {
            LOGGER.log(Level.WARNING, "无法创建文件日志，继续输出到控制台", exception);
        }
    }

    public static Logger get() {
        return LOGGER;
    }
}
