package com.kitflow.util;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * LOGGING (CO5): Configures java.util.logging with a FileHandler appending to
 * logs/kitflow.log using a clean timestamped single-line Formatter.
 */
public class AppLogger {
    private static boolean configured = false;

    private static synchronized void configure() {
        if (configured) return;
        configured = true;
        Logger root = Logger.getLogger("");
        for (Handler h : root.getHandlers()) {
            root.removeHandler(h);
        }
        root.setLevel(Level.INFO);
        Formatter fmt = new Formatter() {
            @Override
            public String format(LogRecord r) {
                return String.format("%1$tF %1$tT [%2$s] %3$s - %4$s%n",
                        new Date(r.getMillis()), r.getLevel(), r.getLoggerName(), r.getMessage());
            }
        };
        try {
            new File("logs").mkdirs();
            FileHandler fh = new FileHandler("logs/kitflow.log", true);
            fh.setFormatter(fmt);
            root.addHandler(fh);
        } catch (IOException e) {
            System.err.println("Could not open log file: " + e.getMessage());
        }
    }

    public static Logger get(Class<?> cls) {
        configure();
        return Logger.getLogger(cls.getSimpleName());
    }
}
