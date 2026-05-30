package com.zak.multiagent.util;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public class ShortLogFormatter extends Formatter {

    private static final DateTimeFormatter TS =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    @Override
    public String format(LogRecord r) {
        StringBuilder sb = new StringBuilder();
        sb.append(TS.format(r.getInstant())).append(' ')
                .append(r.getLevel()).append(' ')
                .append(shortName(r.getLoggerName())).append(" - ")
                .append(formatMessage(r)).append(System.lineSeparator());

        if (r.getThrown() != null) {
            Throwable t = r.getThrown();
            sb.append(t).append(System.lineSeparator());
            for (StackTraceElement el : t.getStackTrace()) {
                sb.append("    at ").append(el).append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    private String shortName(String name) {
        if (name == null) {
            return "?";
        }
        int dot = name.lastIndexOf('.');
        return dot < 0 ? name : name.substring(dot + 1);
    }
}
