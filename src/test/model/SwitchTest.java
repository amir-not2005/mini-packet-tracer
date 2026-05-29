package model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class SwitchTest {
    Node sw1;

    @Before
    public void runBefore() {
        sw1 = new Switch("sw1");
    }

    @Test
    public void testConstructor() {
        assertEquals("sw1", sw1.getName());
        assertEquals(10, sw1.getInterfaces().size());
        assertEquals(2, sw1.getProtocolHandlers().size());
    }
}
