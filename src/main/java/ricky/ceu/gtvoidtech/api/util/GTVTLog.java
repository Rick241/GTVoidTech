package ricky.ceu.gtvoidtech.api.util;

import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

public final class GTVTLog {

    public static Logger logger;

    private GTVTLog() {}

    public static void info(String message, Object... params) {
        if (logger != null) {
            logger.info(message, params);
        }
    }

    public static void warn(String message, Object... params) {
        if (logger != null) {
            logger.warn(message, params);
        }
    }

    public static void error(String message, Object... params) {
        if (logger != null) {
            logger.error(message, params);
        }
    }

    public static void debug(String message, Object... params) {
        if (logger != null) {
            logger.debug(message, params);
        }
    }

    public static void init(@NotNull Logger modLogger) {
        logger = modLogger;
    }
}
