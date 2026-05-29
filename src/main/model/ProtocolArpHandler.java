package model;

// Represents ARP protocol (when MAC address of destination is not known)
// dictates how a node should handle an ARP packet 
public class ProtocolArpHandler implements Protocol {

    // Requires: packet has protocol
    // Effects: sends broadcast ARP request to all interfaces.
    // Returns true if successful; false otherwise
    @Override
    public boolean send(Node node, Interface iface, Packet pkt) {
        boolean isSuccess = false;
        isSuccess = node.broadcast(pkt, null);

        return isSuccess;
    }

    // Requires: packet has protocol
    // Effects: node completes instructions defined in the ARP protocol logic
    // (here). Returns true if successful and false otherwise
    @Override
    public boolean receive(Node node, Interface iface, Packet pkt) {

        boolean isSuccess = false;

        // learn sender (Correct - do this first regardless of packet type)
        if (!node.isInArpTable(pkt.getSrcIp())) {
            node.putIntoArpTable(pkt.getSrcIp(), pkt.getSrcMac());
        }

        // 1. If it's an ARP REPLY: just exit, job done (MAC learned).
        if (pkt.getPayload() != null && pkt.getPayload().equals("ARP_REPLY")) {
            return true; // Successfully received and processed the reply.
        }

        // 2. If it's an ARP REQUEST, are we the target?
        if (iface.getIpAddress().toString().equals(pkt.getDstIp().toString())) {
            // Yes, we are the target: send ARP REPLY (unicast)
            Packet reply = new Packet(
                    iface.getIpAddress(), // SRC IP: our IP
                    pkt.getSrcIp(), // DST IP: original sender's IP
                    iface.getMacAddress(), // SRC MAC: our MAC
                    pkt.getSrcMac(), // DST MAC: original sender's MAC
                    ProtocolType.ARP,
                    "ARP_REPLY");
            isSuccess = node.unicast(reply); // Note: unicast needs to be fixed first!
        } else if (node.getNodeType() == NodeType.SWITCH) {
            // For a simple Layer 2 simulation, the broadcast should continue.
            // Note: ARP is designed to be self-limiting by its TTL and subnet scope, which
            // isn't modeled here.

            // Re-broadcast ARP request
            pkt.setProtocolType(ProtocolType.ARP);
            isSuccess = node.broadcast(pkt, iface);
        }

        return isSuccess;
    }

    // Effects: returns protocol's type
    @Override
    public ProtocolType getType() {
        return ProtocolType.ARP;
    }
}
