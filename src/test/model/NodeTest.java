package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class NodeTest {
    Node node;
    Protocol protocol;
    boolean isSuccess;
    Packet pkt;
    IPv4Address recordedIp;
    MacAddress recordedMac;
    IPv4Address pktIp;
    MacAddress pktMac;

    @Before
    public void runBefore() {
        node = new Computer("pc1");
        protocol = new ProtocolArpHandler();
        pktIp = new IPv4Address();
        pktMac = new MacAddress();
        pkt = new Packet(new IPv4Address(), pktIp, new MacAddress(), pktMac, ProtocolType.ARP,
                "test");
        recordedIp = new IPv4Address();
        recordedMac = new MacAddress();

    }

    @Test
    public void testConstructor() {
        assertEquals("pc1", node.getName());
        assertEquals(2, node.getProtocolHandlers().size());
        assertEquals(1, node.getInterfaces().size());
        assertEquals(0, node.getArpTable().size());
    }

    @Test
    public void testRegisterProtocol() {
        node.registerProtocol(protocol);
        assertEquals(2, node.getProtocolHandlers().size());
        assertTrue(node.getProtocolHandlers().containsKey(ProtocolType.ARP));
    }

    @Test
    public void testIsInArpTable() {
        assertFalse(node.isInArpTable(new IPv4Address()));
        recordedIp = new IPv4Address();
        recordedMac = new MacAddress();
        node.getArpTable().put(recordedIp, recordedMac);
    }

    @Test
    public void testPutIntoArpTable() {
        node.putIntoArpTable(pktIp, pktMac);
        assertEquals(1, node.getArpTable().size());
        node.putIntoArpTable(pktIp, pktMac);
        assertEquals(1, node.getArpTable().size());
    }

    @Test
    public void testUnicast() {
        assertFalse(node.unicast(pkt));
        node.arpTable.put(pktIp, pktMac);
        assertFalse(node.unicast(pkt));
    }

    @Test
    public void testBroadcast() {
        assertFalse(node.broadcast(pkt, null));
        node.arpTable.put(pktIp, pktMac);
        assertFalse(node.broadcast(pkt, null));
    }

    @Test
    public void testHandlePacket() {
        isSuccess = node.handlePacket(node.getInterfaces().get(0), pkt);
        assertFalse(isSuccess);
        node.registerProtocol(protocol);
        assertFalse(isSuccess);
    }

}
