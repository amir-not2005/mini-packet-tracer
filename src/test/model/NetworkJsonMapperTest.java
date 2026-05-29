package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import persistence.NetworkJsonMapper;

public class NetworkJsonMapperTest {
    private Network network;
    private String filePath = "test_network.json";

    @Before
    public void setUp() throws Exception {
        // Clear static sets to avoid duplicates between tests

        network = new Network("TestNet");

        Computer pc1 = (Computer) network.addNode(NodeType.COMPUTER, "pc1");
        Computer pc2 = (Computer) network.addNode(NodeType.COMPUTER, "pc2");
        Switch sw1 = (Switch) network.addNode(NodeType.SWITCH, "sw1");

        // Create interfaces
        Interface pc1if = pc1.getInterfaces().get(0);
        Interface pc2if = pc2.getInterfaces().get(0);
        Interface sw1p1 = sw1.getInterfaces().get(1);
        Interface sw1p2 = sw1.getInterfaces().get(2);

        // Connect interfaces
        pc1if.attach(sw1p1);
        pc2if.attach(sw1p2);
        sw1p1.attach(pc1if);
        sw1p2.attach(pc2if);
    }

    @After
    public void deleteFile() throws Exception {
        File f = new File(filePath);
        if (f.exists()) {
            f.delete();
        }
    }

    @Test
    public void testSaveAndLoadNetwork() throws Exception {
        // Save and basic load check
        NetworkJsonMapper.toJson(network, filePath);
        File f = new File(filePath);
        assertTrue(f.exists());
        assertTrue(f.length() > 0);

        // Load from json
        Network restored = NetworkJsonMapper.fromJson(filePath);
        assertNotNull(restored);
        assertEquals(network.getNodes().size(), restored.getNodes().size());

        // Detailed verification methods
        verifyNodes(network, restored);

        // Optional: Clean up the file after the test
        f.delete();
    }

    // Helper method
    private void verifyNodes(Network original, Network restored) {
        for (int i = 0; i < original.getNodes().size(); i++) {
            Node originalNode = original.getNodes().get(i);
            Node loadedNode = restored.getNodes().get(i);
            assertEquals(originalNode.getName(), loadedNode.getName());

            verifyInterfaces(originalNode, loadedNode);
            verifyArpTables(originalNode, loadedNode);
        }
    }

    // Helper method to verify all interfaces within two nodes
    private void verifyInterfaces(Node original, Node loaded) {
        assertEquals(original.getInterfaces().size(), loaded.getInterfaces().size());
        for (int j = 0; j < original.getInterfaces().size(); j++) {
            Interface origIf = original.getInterfaces().get(j);
            Interface loadIf = loaded.getInterfaces().get(j);

            // Basic interface properties
            assertEquals(origIf.getName(), loadIf.getName());
            assertEquals(origIf.getMacAddress().toString(), loadIf.getMacAddress().toString());

            // IP Address verification
            if (origIf.getIpAddress() != null) {
                assertEquals(origIf.getIpAddress().toString(), loadIf.getIpAddress().toString());
            } else {
                assertNull(loadIf.getIpAddress());
            }

            // Connected interface (ifaceB) verification
            verifyIfaceB(origIf, loadIf);
        }
    }

    // Helper method to verify the connected interface (ifaceB)
    private void verifyIfaceB(Interface originalIf, Interface loadedIf) {
        if (originalIf.getIfaceB() != null) {
            assertNotNull(loadedIf.getIfaceB());
            assertEquals(originalIf.getIfaceB().getName(), loadedIf.getIfaceB().getName());
        } else {
            assertNull(loadedIf.getIfaceB());
        }
    }

    // Helper method to verify ARP tables within two nodes
    private void verifyArpTables(Node original, Node loaded) {
        assertEquals(original.getArpTable().size(), loaded.getArpTable().size());

        // Iterate through original table and verify corresponding entry in loaded table
        for (IPv4Address ip : original.getArpTable().keySet()) {
            MacAddress macOrig = original.getArpTable().get(ip);
            boolean found = false;

            // This inner loop handles the case where Map iteration order might change
            // during save/load
            for (IPv4Address ipLoad : loaded.getArpTable().keySet()) {
                if (ip.toString().equals(ipLoad.toString())) {
                    assertEquals(macOrig.toString(), loaded.getArpTable().get(ipLoad).toString());
                    found = true;
                    break;
                }
            }
            assertTrue(found);
        }
    }

}
