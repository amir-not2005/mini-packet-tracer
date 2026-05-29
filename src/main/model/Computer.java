package model;

// Represents a computer object that has 1 interface with 
// predefined unique mac and ip addresses 
// as well as the "ping" method to send packets to a certain ip address
// Can handle ICMP and ARP protocols
public class Computer extends Node {

    // Modifies: this
    // Effects: instantiates computer with random and unique mac, ip addresses
    Computer(String name) {
        super(name);
        this.nodeType = NodeType.COMPUTER;
        this.interfaces.add(new Interface(name + "_eth0", new MacAddress(), new IPv4Address(), this));
        this.registerProtocol(new ProtocolArpHandler());
        this.registerProtocol(new ProtocolIcmpHandler());
    }

    // Modifies: all related nodes' arpTable and Packet.
    // Effects: Updates arpTable of related devices as well as
    // sends a ping message according to the ICMP protocol:
    // 1. Check ARP table for records about destination
    // 1.1. not found -> send ARP request (Broadcast) packet
    // 1.2. yes found -> send ICMP (inicast) packet
    public boolean ping(IPv4Address dstIp) {
        boolean isSuccess = false;

        // check arp table
        Interface iface = this.getInterfaces().get(0);
        Packet pkt = new Packet(iface.getIpAddress(), dstIp, iface.getMacAddress(), null, null, null);
        if (this.isInArpTable(dstIp)) {
            // send ICMP packet
            pkt.setProtocolType(ProtocolType.ICMP);
            isSuccess = this.getProtocolHandlers().get(ProtocolType.ICMP).send(this, this.getInterfaces().get(0), pkt);
        } else {
            // send ARP packet
            pkt.setProtocolType(ProtocolType.ARP);
            isSuccess = this.getProtocolHandlers().get(ProtocolType.ARP).send(this, this.getInterfaces().get(0), pkt);
        }

        return isSuccess;
    }
}
