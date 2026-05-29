package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class InterfaceTest {
    Node pc1;
    Node pc2;
    Interface iface1;
    Interface iface2;
    String mac;
    String ip;
    Packet pkt;

    @Before
    public void runBefore() {
        pc1 = new Computer("pc1");
        pc2 = new Computer("pc2");
        iface1 = new Interface("pc1_eth0", new MacAddress(), new IPv4Address(), pc1);
        iface2 = new Interface("pc2_eth0", new MacAddress(), new IPv4Address(), pc2);
        mac = iface1.getMacAddress().toString();
        ip = iface1.getIpAddress().toString();
        pkt = new Packet(iface1.getIpAddress(), iface2.getIpAddress(), iface1.getMacAddress(), null,
                ProtocolType.ARP, "test");
    }

    @Test
    public void testConstructor() {
        assertEquals("pc1_eth0", iface1.getName());
        mac = iface1.getMacAddress().toString();
        ip = iface1.getIpAddress().toString();
        assertTrue(MacAddress.isValid(mac));
        assertTrue(IPv4Address.isValid(ip));
        assertEquals(pc1, iface1.getParent());
    }

    @Test
    public void testSend() {
        assertFalse(iface1.send(pkt));
        iface1.attach(iface2);
        assertFalse(iface1.send(pkt));
    }

    @Test
    public void testReceive() {
        assertFalse(iface2.receive(pkt));
        iface2.attach(iface1);
        assertFalse(iface2.receive(pkt));
    }

    @Test
    public void testAttach() {
        iface1.attach(iface2);
        assertEquals(iface2, iface1.getIfaceB());
        assertEquals(iface1, iface2.getIfaceB());
    }

    @Test
    public void testDetach() {
        iface1.attach(iface2);
        iface1.detach();
        assertEquals(null, iface1.getIfaceB());
        assertEquals(null, iface2.getIfaceB());
    }

    @Test
    public void testGetName() {
        assertEquals("pc1_eth0", iface1.getName());
    }

    @Test
    public void testGetMacAddress() {
        assertEquals(mac, iface1.getMacAddress().toString());
    }

    @Test
    public void testGetIpAddress() {
        assertEquals(ip, iface1.getIpAddress().toString());
    }

    @Test
    public void testGetParent() {
        assertEquals(pc1, iface1.getParent());
    }

    @Test
    public void testGetIfaceB() {
        assertEquals(null, iface1.getIfaceB());
        iface1.attach(iface2);
        assertEquals(iface2, iface1.getIfaceB());
        assertEquals(iface1, iface2.getIfaceB());
    }

}
