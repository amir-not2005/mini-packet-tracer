package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class NetworkTest {
    Network net;

    @Before
    public void runBefore() {
        net = new Network("net");
    }

    @Test
    public void testConstructor() {
        assertEquals("net", net.getName());
        assertEquals(0, net.getNodes().size());
    }

    @Test
    public void testAddNode() {
        net.addNode(NodeType.COMPUTER, "pc1");
        assertEquals(1, net.getNodes().size());
    }

    @Test
    public void removeNode() {
        net.addNode(NodeType.COMPUTER, "pc1");
        net.removeNode("pc1");
        assertEquals(0, net.getNodes().size());
    }

    @Test
    public void testIsUniqueNodeName() {
        assertTrue(net.isUniqueNodeName("pc1"));
        net.addNode(NodeType.COMPUTER, "pc1");
        assertFalse(net.isUniqueNodeName("pc1"));
    }
}
