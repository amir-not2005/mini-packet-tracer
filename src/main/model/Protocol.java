package model;

// Represents a protocol that dictates how a packet should be received by a node
public interface Protocol {

    // Requires: packet has protocol
    // Effects: node completes instructions defined in the protocol logic. Returns
    // true if successful and false otherwise
    public boolean receive(Node node, Interface iface, Packet packet);

    // Requires: packet has protocol
    // Effects: node completes instructions defined in the protocol logic. Returns
    // true if successful and false otherwise
    public boolean send(Node node, Interface iface, Packet packet);

    // Effects: returns protocol's type
    public ProtocolType getType();
}
