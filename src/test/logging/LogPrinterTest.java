package logging;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class LogPrinterTest {

    private LogPrinter printer;
    private EventLog log;

    @Before
    public void setUp() {
        printer = LogPrinter.getInstance();
        printer.reset();

        // Reset the log before each test
        log = EventLog.getInstance();
        log.clear();
    }

    @Test
    public void testSingletonInstance() {
        LogPrinter p2 = LogPrinter.getInstance();
        assertSame("LogPrinter should return same instance", printer, p2);
    }

    @Test
    public void testLogPrintWithSingleEvent() {
        Event e = new Event("Test event");
        log.logEvent(e);

        String output = printer.logPrint();
        assertTrue("Output should contain event description",
                output.contains("Test event"));
    }

    @Test
    public void testLogPrintWithMultipleEvents() {
        Event e1 = new Event("Event A");
        Event e2 = new Event("Event B");

        log.logEvent(e1);
        log.logEvent(e2);

        String output = printer.logPrint();

        assertTrue(output.contains("Event A"));
        assertTrue(output.contains("Event B"));
    }

    @Test
    public void testLogPrintAfterClear() {
        log.logEvent(new Event("Before clear"));
        log.clear();

        String output = printer.logPrint();

        assertTrue("Output should contain clear message",
                output.contains("Event log cleared."));
    }

    @Test
    public void testLogPrintOnEmptyLog() {
        String output = printer.logPrint();

        assertTrue("Should contain default clear message",
                output.contains("Event log cleared."));
    }
}
