package logging;

// Log printer singleton used to print all the events from event log
public class LogPrinter {
    private static LogPrinter logPrinter;
    private StringBuilder log;

    // Effects: prevent external construction and creates an empty log message
    private LogPrinter() {
        log = new StringBuilder();
    }

    // Effects: creates a new LogPrinter instance if it doesn't exist and returns
    // the existing one if exists
    public static LogPrinter getInstance() {
        if (logPrinter == null) {
            logPrinter = new LogPrinter();
        }

        return logPrinter;
    }

    // Effects: builds a message of events from the registered events in EventLog
    public String logPrint() {
        EventLog el = EventLog.getInstance();
        for (Event ev : el) {
            log.append(ev.toString());
        }

        return log.toString();
    }

    // Effects: resets internal log buffer
    public void reset() {
        log = new StringBuilder();
    }
}
