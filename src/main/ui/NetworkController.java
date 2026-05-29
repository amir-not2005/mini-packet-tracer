package ui;

import model.Computer;
import model.Interface;
import model.IPv4Address;
import model.Network;
import model.Node;
import model.NodeType;
import persistence.NetworkJsonMapper;

// Represents the controller that exposes app's internal commands
public class NetworkController {
    private Network network;

    // Requires: network
    // Modifies: this
    // Effects: instantiates the network controller object and passes a new Network
    // object
    public NetworkController(Network network) {
        this.network = network;
    }

    // Effects: returns this network's name
    public String getNetworkName() {
        return network.getName();
    }

    // Effects: saves to json
    public void toJson() throws Exception {
        NetworkJsonMapper.toJson(network, "data/" + network.getName() + ".json");
    }

    // Modifies: this
    // Effects: loads json file
    public void fromJson(String filename) throws Exception {
        Network network = NetworkJsonMapper.fromJson(filename);
        this.network = network;
    }

    // Requires: nodeType is "computer" or "switch".
    // Modifies: network
    // Effects: adds a new specified node into the network
    public void addNode(String nodeType, String name) {
        network.addNode(NodeType.valueOf(nodeType.toUpperCase()), name);
    }

    // Requires: node with such name exists
    // Modifies: network
    // Effects: adds a new specified node into the network
    public void removeNode(String name) {
        network.removeNode(name);
    }

    // Effects: prints out the list of current nodes in the network
    public void listDevices() {
        for (Node node : network.getNodes()) {
            System.out.println("- " + node.getName());
        }
    }

    // Effects: if found, prints node's detailed informaition (ARP table, mac, ip,
    // name, interfaces, connections); otherwies not found message is printed
    public void showDevice(String name) {
        Node node = network.findNodeByName(name);
        if (node == null) {
            System.out.println("Device not found: " + name);
            return;
        }
        System.out.println(node.toString());
    }

    // Effects: if found both devices and ifaces, attach two specified interfaces;
    // otherwise print the not found message
    public void connect(String nameNodeAndIfaceA, String nameNodeAndIfaceB) {
        String[] src = nameNodeAndIfaceA.split(":");
        String[] dst = nameNodeAndIfaceB.split(":");
        String nameNodeA = src[0];
        String nameIfaceA = src[1];
        String nameNodeB = dst[0];
        String nameIfaceB = dst[1];

        Node nodeA = network.findNodeByName(nameNodeA);
        Node nodeB = network.findNodeByName(nameNodeB);
        if (nodeA == null || nodeB == null) {
            System.out.println("One or both devices not found.");
            return;
        }

        Interface ifaceA = nodeA.findInterfaceByName(nameIfaceA);
        Interface ifaceB = nodeB.findInterfaceByName(nameIfaceB);
        if (ifaceA == null || ifaceB == null) {
            System.out.println("One or both interfaces not found.");
            return;
        }
        ifaceA.attach(ifaceB);
        boolean connected = (ifaceA.getIfaceB() != null && ifaceB.getIfaceB() != null);
        System.out.println(
                connected ? "Connected " + nameNodeAndIfaceA + " ↔ " + nameNodeAndIfaceB : "Couldn't connect.");
    }

    // Effects: if found both devices and ifaces, detach two specified interfaces;
    // otherwise print the not found message
    public void disconnect(String nameNodeAndIfaceA, String nameNodeAndIfaceB) {
        String[] src = nameNodeAndIfaceA.split(":");
        String[] dst = nameNodeAndIfaceB.split(":");
        String nameNodeA = src[0];
        String nameIfaceA = src[1];
        String nameNodeB = dst[0];
        String nameIfaceB = dst[1];

        Node nodeA = network.findNodeByName(nameNodeA);
        Node nodeB = network.findNodeByName(nameNodeB);
        if (nodeA == null || nodeB == null) {
            System.out.println("One or both devices not found.");
            return;
        }

        Interface ifaceA = nodeA.findInterfaceByName(nameIfaceA);
        Interface ifaceB = nodeB.findInterfaceByName(nameIfaceB);
        if (ifaceA == null || ifaceB == null) {
            System.out.println("One or both interfaces not found.");
            return;
        }
        ifaceA.detach();
        boolean disconnected = (ifaceA.getIfaceB() == null && ifaceB.getIfaceB() == null);
        System.out.println(
                disconnected ? "Disconnected " + nameNodeAndIfaceA + " ↔ " + nameNodeAndIfaceB
                        : "Couldn't disconnect.");
    }

    // Effects: if found the source device and IP is valid, send a ping (ICMP)
    // packet; otherwise print the not found or IP not valid message.
    public void ping(String src, String dest) {
        Node a = network.findNodeByName(src);
        if (a == null || !IPv4Address.isValid(dest)) {
            System.out.println("Device not found or IP invalid");
            return;
        } else if (a.getNodeType() != NodeType.COMPUTER) {
            System.out.println("Only Computers can send ping requests");
            return;
        }
        Computer pc = (Computer) a;
        boolean success = pc.ping(new IPv4Address(dest));
        System.out.println(success ? "Ping successful!" : "Ping failed.");
    }

    public Network getNetwork() {
        return network;
    }

    public void setNetwork(Network network) {
        this.network = network;
    }
}
