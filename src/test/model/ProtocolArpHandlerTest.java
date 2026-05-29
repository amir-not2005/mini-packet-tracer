package model;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProtocolArpHandlerTest {

    private Node pc1;
    private Node pc2;
    private Protocol arph1;
    private Protocol arph2;
    private Interface iface1;
    private Interface iface2;
    private Packet pkt1;
    private Packet pkt2;

    @Before
    public void runBefore() {
        pc1 = new Computer("pc1");
        arph1 = pc1.getProtocolHandlers().get(ProtocolType.ARP);
        pc2 = new Computer("pc2");
        arph2 = pc2.getProtocolHandlers().get(ProtocolType.ARP);
        iface1 = pc1.getInterfaces().get(0);
        iface2 = pc2.getInterfaces().get(0);

        pkt1 = new Packet(iface1.getIpAddress(), iface2.getIpAddress(), iface1.getMacAddress(), null, ProtocolType.ARP,
                null);
        pkt1 = new Packet(iface1.getIpAddress(), iface2.getIpAddress(), iface1.getMacAddress(), null, ProtocolType.ICMP,
                null);
    }

    @Test
    public void testReceive() {
        assertFalse(arph1.receive(pc1, iface1, pkt1));
        iface1.attach(iface2);
        assertFalse(arph1.receive(pc1, iface1, pkt1));
    }

    @Test
    public void testGetType() {
        assertEquals(ProtocolType.ARP, arph1.getType());
    }

}