// TODO: check

package model;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProtocolIcmpHandlerTest {

    private Node pc1;
    private Node pc2;
    private Protocol icmph1;
    private Protocol icmph2;
    private Interface iface1;
    private Interface iface2;
    private Packet pkt1;
    private Packet pkt2;

    @Before
    public void runBefore() {
        pc1 = new Computer("pc1");
        icmph1 = pc1.getProtocolHandlers().get(ProtocolType.ICMP);
        pc2 = new Computer("pc2");
        icmph2 = pc2.getProtocolHandlers().get(ProtocolType.ICMP);
        iface1 = pc1.getInterfaces().get(0);
        iface2 = pc2.getInterfaces().get(0);

        pkt1 = new Packet(iface1.getIpAddress(), iface2.getIpAddress(), iface1.getMacAddress(), null, ProtocolType.ICMP,
                null);
        pkt1 = new Packet(iface1.getIpAddress(), iface2.getIpAddress(), iface1.getMacAddress(), null, ProtocolType.ARP,
                null);
    }

    @Test
    public void testSend() {
    }

    @Test
    public void testReceive() {
    }

    @Test
    public void testGetType() {
        assertEquals(ProtocolType.ICMP, icmph1.getType());
    }

}