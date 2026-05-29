package model;

// Represents ICMP protocol (when MAC address of destination is known)
// dictates how a node should handle an ICMP packet 
public class ProtocolIcmpHandler implements Protocol {

    // Required: destination ip-mac address is in arp table of sender
    // Effects: sends unicast packet to the other receiver interface recorded in arp
    // table. Returns true if successful; false otherwise
    @Override
    public boolean send(Node node, Interface iface, Packet pkt) {
        boolean isSuccess = false;
        pkt.setProtocolType(ProtocolType.ICMP);
        pkt.setDstMac(node.getArpTable().get(pkt.getDstIp()));
        pkt.setPayload("ping");
        isSuccess = node.unicast(pkt);

        return isSuccess;
    }

    // Required: packet protocol is ICMP
    // Modifies: packet
    // Effects: receive ICMP packet from sender. Compare with destination mac
    // address. Resend further if not this node. When packet reaches destination,
    // set payload to "pong" and send ICMP reply message.
    @Override
    public boolean receive(Node node, Interface iface, Packet pkt) {
        boolean isSuccess = false;

        // prevent infinite call stack.
        if (iface.getMacAddress() == pkt.getDstMac() && pkt.getPayload().equals("pong")) {
            return true;
        }

        if (iface.getMacAddress() == pkt.getDstMac()) {
            // destination reached
            Packet reply = new Packet(
                    pkt.getDstIp(), // new src = original dst
                    pkt.getSrcIp(), // new dst = original src
                    iface.getMacAddress(),
                    pkt.getSrcMac(),
                    ProtocolType.ICMP,
                    "pong");
            isSuccess = node.unicast(reply);
        } else {
            this.send(node, iface, pkt);
        }

        return isSuccess;
    }

    // Effects: returns protocol's type
    @Override
    public ProtocolType getType() {
        return ProtocolType.ICMP;
    }
}