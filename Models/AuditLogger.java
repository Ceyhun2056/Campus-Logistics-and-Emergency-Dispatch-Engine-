package Models;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AuditLogger {

    private static class LogEntry {
        private final String message;
        private final String time;
        private final boolean success;

        private LogEntry(String message, String time, boolean success) {
            this.message = message;
            this.time = time;
            this.success = success;
        }

        public String getMessage() {
            return this.message;
        }

        public String getTime() {
            return this.time;
        }

        public boolean isSuccess() {
            return this.success;
        }
    }

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static LogEntry[] logs = new LogEntry[10];
    private static int size = 0;

    public static void Log(String message, boolean success) {
        // Double the array size when full
        if (size == logs.length) {
            LogEntry[] larger = new LogEntry[logs.length * 2];
            
            for (int i = 0; i < size; i++) {
                larger[i] = logs[i];
            }

            logs = larger;
        }

        logs[size++] = new LogEntry(message, LocalTime.now().format(TIME_FORMAT), success);
    }

    private static int getSize() {
        return size;
    }

    private static LogEntry getAt(int index) {
        if (index < 0 || index >= size) {
            throw new IllegalArgumentException("Invalid log index.");
        }

        return logs[index];
    }

    public static void ShowAuditLogs() {
        int count = AuditLogger.getSize();
        String[] rows = new String[count];
        int succeeded = 0;

        for (int i = 0; i < count; i++) {
            AuditLogger.LogEntry log = AuditLogger.getAt(i);

            if (log.isSuccess()) {
                succeeded++;
            }

            rows[i] = String.format("%-4d│ %s │ %s │ %s", i + 1, log.getTime(), log.isSuccess() ? "✔ OK  " : "✖ FAIL", log.getMessage());
        }

        String header = String.format("%-4s│ %-8s │ %-6s │ %s", "#", "TIME", "STATUS", "DESCRIPTION");
        String footer = "Total: " + count + "   ✔ " + succeeded + "   ✖ " + (count - succeeded);

        String title = "═[ AUDIT LOG ]";
        int width = Math.max(header.length(), footer.length()) + 4;
        
        for (String row : rows) {
            width = Math.max(width, row.length() + 4);
        }

        java.io.PrintStream out = new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8);
        String divider = "╟" + "─".repeat(width) + "╢";

        out.println("╔" + title + "═".repeat(width - title.length()) + "╗");
        out.println(boxLine(header, width));
        out.println(divider);

        if (count == 0) {
            out.println(boxLine("(no logs yet)", width));
        }

        for (String row : rows) {
            out.println(boxLine(row, width));
        }

        out.println(divider);
        out.println(boxLine(footer, width));
        out.println("╚" + "═".repeat(width) + "╝");
    }

    private static String boxLine(String text, int width) {
        return "║  " + text + " ".repeat(width - 2 - text.length()) + "║";
    }
}