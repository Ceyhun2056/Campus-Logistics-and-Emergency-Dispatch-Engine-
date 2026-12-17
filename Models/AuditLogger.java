package Models;

public class AuditLogger {

    private static class LogEntry {
        private final String message;
        private final long eventNumber;
        private final boolean success;

        private LogEntry(String message, long eventNumber, boolean success) {
            this.message = message;
            this.eventNumber = eventNumber;
            this.success = success;
        }

        public String getMessage() {
            return this.message;
        }

        public long getEventNumber() {
            return this.eventNumber;
        }

        public boolean isSuccess() {
            return this.success;
        }
    }

    //Each node links to both its previous and next entry.
    private static class Node {
        private final LogEntry data;
        private Node previous;
        private Node next;

        private Node(LogEntry data) {
            this.data = data;
        }
    }

    private static Node head;
    private static Node tail;
    private static int size = 0;
    private static long nextEventNumber = 1;

    public static void Log(String message, boolean success) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Log message cannot be empty.");
        }

        //Append at the tail; existing entries are never changed or removed.
        LogEntry entry = new LogEntry(message, nextEventNumber, success);
        Node newNode = new Node(entry);
        if (head == null) {
            head = newNode;
        } else {
            newNode.previous = tail;
            tail.next = newNode;
        }
        tail = newNode;
        size++;
        nextEventNumber++;
    }

    public static void ShowAuditLogs() {
        int count = size;
        String[] rows = new String[count];
        int succeeded = 0;

        Node current = head;
        for (int i = 0; i < count; i++) {
            LogEntry log = current.data;

            if (log.isSuccess()) {
                succeeded++;
            }

            rows[i] = String.format("%-4d│ %s │ %s │ %s", i + 1, log.getEventNumber(), log.isSuccess() ? "✔ OK  " : "✖ FAIL", log.getMessage());
            current = current.next;
        }

        String header = String.format("%-4s│ %-8s │ %-6s │ %s", "#", "EVENT", "STATUS", "DESCRIPTION");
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