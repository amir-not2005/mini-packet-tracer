package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class IPv4AddressTest {
    IPv4Address ip1;
    IPv4Address ip2;

    @Before
    public void runBefore() {
        IPv4Address.resetAssignedIPs();
        ip1 = new IPv4Address();
        ip2 = new IPv4Address("192.168.1.1");
    }

    @Test
    public void testConstructor() {
        assertEquals(2, IPv4Address.getAssignedIPs().size());
        assertTrue(IPv4Address.getAssignedIPs().contains(ip1.toString()));
        assertTrue(IPv4Address.getAssignedIPs().contains(ip2.toString()));
    }

    @Test
    public void testGenerateUniqueIp() {
        ip2 = new IPv4Address();
        assertEquals(3, IPv4Address.getAssignedIPs().size());
        assertTrue(IPv4Address.getAssignedIPs().contains(ip2.toString()));
    }

    @Test
    public void testIsValid() {
        assertTrue(IPv4Address.isValid(ip1.toString()));
        assertFalse(IPv4Address.isValid("192.168.a.a"));
    }
}
