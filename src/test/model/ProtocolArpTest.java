// TODO: check

package model;

import org.junit.Before;
import org.junit.Test;

public class ProtocolArpTest {
    Network net;
    Node pc1;
    Node pc2;
    Packet pkt;

    @Before
    public void runBefore() {
        net = new Network("net");
        pc1 = net.addNode(NodeType.COMPUTER, "pc1");
        pc2 = net.addNode(NodeType.COMPUTER, "pc2");
        pkt = new Packet(pc1.getInterfaces().get(0).getIpAddress(), pc2.getInterfaces().get(0).getIpAddress(),
                pc1.getInterfaces().get(0).getMacAddress(), null, ProtocolType.ARP, null);
    }

    @Test
    public void send() {
    }

    public void receive() {
    }

}
