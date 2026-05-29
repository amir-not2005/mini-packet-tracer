package model;

// Represents a switch object that has 10 interfaces with 
// predefined unique mac and ip addresses. Can handle ICMP and ARP protocols
public class Switch extends Node {

    // Modifies: this
    // Effects: instantiates switch with random and unique mac.
    Switch(String name) {
        super(name);
        this.nodeType = NodeType.SWITCH;
        for (int i = 0; i < 10; i++) {
            this.interfaces.add(new Interface(name + "_port" + i, new MacAddress(), new IPv4Address(), this));
        }
        this.registerProtocol(new ProtocolArpHandler());
        this.registerProtocol(new ProtocolIcmpHandler());
    }
}
