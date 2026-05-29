package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class MacAddressTest {
    MacAddress mac1;
    MacAddress mac2;

    @Before
    public void runBefore() {
        MacAddress.resetAssignedMacs();
        mac1 = new MacAddress();
        mac2 = new MacAddress("11:22:33:44:55:66");
    }

    @Test
    public void testConstructor() {
        assertEquals(2, MacAddress.getAssignedMacs().size());
        assertTrue(MacAddress.getAssignedMacs().contains(mac1.toString()));
        assertTrue(MacAddress.getAssignedMacs().contains(mac2.toString()));
    }

    @Test
    public void testGenerateUniqueIp() {
        mac1 = new MacAddress();
        assertEquals(3, MacAddress.getAssignedMacs().size());
        assertTrue(MacAddress.getAssignedMacs().contains(mac1.toString()));
    }

    @Test
    public void testIsValid() {
        assertTrue(MacAddress.isValid(mac1.toString()));
        assertFalse(MacAddress.isValid("00:00:00:00:11"));
    }
}
