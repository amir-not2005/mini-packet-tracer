package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class ComputerTest {
    Computer pc1;
    Computer pc2;
    boolean response;

    @Before
    public void runBefore() {
        pc1 = new Computer("pc1");
        pc2 = new Computer("pc2");
    }

    @Test
    public void testConstructor() {
        assertEquals("pc1", pc1.getName());
        assertEquals(1, pc1.getInterfaces().size());
    }

    @Test
    public void testPingNotAttached() {
        // two computers are not attached to each other
        response = pc1.ping(pc2.getInterfaces().get(0).getIpAddress());
        assertFalse(response);
    }

    @Test
    public void testPingAttachedNotInArpTable() {
        // two computers are attached to each other and destination isn't in arp table
        pc1.getInterfaces().get(0).attach(pc2.getInterfaces().get(0));
        response = pc1.ping(pc2.getInterfaces().get(0).getIpAddress());
        assertTrue(response);
        assertEquals(1, pc1.getArpTable().size());
        assertEquals(1, pc2.getArpTable().size());
        assertEquals(pc2.getInterfaces().get(0).getMacAddress(),
                pc1.getArpTable().get(pc2.getInterfaces().get(0).getIpAddress()));
    }

    @Test
    public void testPingAttachedInArpTable() {
        // two computers are attached to each other and destination is in in arp table
        pc1.getInterfaces().get(0).attach(pc2.getInterfaces().get(0));
        response = pc1.ping(pc2.getInterfaces().get(0).getIpAddress());
        response = pc1.ping(pc2.getInterfaces().get(0).getIpAddress());
        assertEquals(pc2.getInterfaces().get(0).getMacAddress(),
                pc1.getArpTable().get(pc2.getInterfaces().get(0).getIpAddress()));
        assertEquals(1, pc2.getArpTable().size());
    }
}
