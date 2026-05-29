package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Represents a network device with implementation of "logical" methods of handling a packet 
public abstract class Node {
    protected String name;
    protected List<Interface> interfaces;
    protected Map<ProtocolType, Protocol> protocolHandlers;
    protected Map<IPv4Address, MacAddress> arpTable;
    protected NodeType nodeType;

    // Modifies: this
    // Effects: instantiates a specific node
    Node(String name) {
        this.name = name;
        protocolHandlers = new HashMap<>();
        interfaces = new ArrayList<>();
        arpTable = new HashMap<>();
    }

    // Requires: protocol must be registered in ProtocolType and have a handler
    // Modifies: this
    // Effects: assigns protocol and protocol handler to a device
    public void registerProtocol(Protocol protocol) {
        protocolHandlers.put(protocol.getType(), protocol);
    }

    // Requires: packet should have a protocol type
    // Effects: calls a protocol specific receive function in a node instance. If
    // received, return true; otherwise return false
    public boolean handlePacket(Interface iface, Packet pkt) {
        boolean isSuccess = false;
        Protocol p = protocolHandlers.get(pkt.getProtocolType());
        if (p != null) {
            isSuccess = p.receive(this, iface, pkt);
        }

        return isSuccess;
    }

    // Effects: returns true if dst ip is in arp table; false otherwise
    public boolean isInArpTable(IPv4Address dstIp) {
        return arpTable.containsKey(dstIp);
    }

    // Requires: packet dst (ip), src (ip, mac) and interfaces not null
    // Effects: sends the packet through all interfaces, except where the packet was
    // received from. Return true if everything was send successfuly; false otherise
    public boolean broadcast(Packet pkt, Interface exceptReceivedFrom) { // TODO: call broadcast based on ip
        boolean isSuccess = false;
        for (Interface iface : interfaces) {
            if (iface != exceptReceivedFrom && iface.getIfaceB() != null) { // TODO: (old) Error here ???
                pkt.setSrcIp(iface.getIpAddress());
                pkt.setSrcMac(iface.getMacAddress());
                isSuccess = iface.send(pkt);
            }
        }

        return isSuccess;
    }

    // Requires: packet dst (ip), src (ip, mac) and dst (mac) is in ARP table
    // Effects: fetches the mac address of ifaceB using the given ip address. Sends
    // packet through the connected interface. Return true if successful and false
    // otherwise
    // Corrected logic for a Host (assuming one interface) or simplified Node:
    public boolean unicast(Packet pkt) {
        MacAddress macDstAddress = arpTable.get(pkt.getDstIp());

        // CRITICAL: The packet needs the L2 destination Mac Address!
        pkt.setDstMac(macDstAddress);

        // Find the correct local interface to send from (simple for a Host with one
        // interface)
        Interface localIface = this.getInterfaces().get(0);

        // Set L2 source based on the sending interface
        pkt.setSrcIp(localIface.getIpAddress());
        pkt.setSrcMac(localIface.getMacAddress());

        return localIface.send(pkt); // Send it!
    }

    // Effects: returns name
    public String getName() {
        return name;
    }

    // Effects: return node type
    public NodeType getNodeType() {
        return nodeType;
    }

    // Effects: returns protocol handlers
    public Map<ProtocolType, Protocol> getProtocolHandlers() {
        return protocolHandlers;
    }

    // Effects: returns interfaces
    public List<Interface> getInterfaces() {
        return interfaces;
    }

    // Effects: returns arp table
    public Map<IPv4Address, MacAddress> getArpTable() {
        return arpTable;
    }

    // Modifies: this
    // Effects: adds the ip:mac hashmap into arp table
    public void putIntoArpTable(IPv4Address ip, MacAddress mac) {
        this.getArpTable().put(ip, mac);
    }

    // Effects: return interface by its name; otherwise null
    public Interface findInterfaceByName(String name) {
        for (Interface iface : interfaces) {
            if (iface.getName().equals(name)) {
                return iface;
            }
        }
        return null;
    }

    // Effects: returns a formatted string of available protocol handlers
    public String toStringProtocolHandlers() {
        StringBuilder sb = new StringBuilder();
        sb.append("  Protocol Handlers:\n");
        if (protocolHandlers.isEmpty()) {
            sb.append("    (none)\n");
        } else {
            for (ProtocolType type : protocolHandlers.keySet()) {
                sb.append("    - ").append(type).append("\n");
            }
        }
        return sb.toString();
    }

    // Effects: returns a formatted string of interfaces of the node
    private String toStringInterfaces() {
        StringBuilder sb = new StringBuilder();
        sb.append("  Interfaces:\n");
        if (interfaces.isEmpty()) {
            sb.append("    (none)\n");
        } else {
            for (Interface iface : interfaces) {
                sb.append("    - ")
                        .append(iface.getName() != null ? iface.getName() : "Unnamed")
                        .append(" [IP: ").append(iface.getIpAddress())
                        .append(", MAC: ").append(iface.getMacAddress()).append("]");

                Interface connected = iface.getIfaceB();
                if (connected != null && connected.getParent() != null) {
                    sb.append("  --> connected to ")
                            .append(connected.getParent().getName())
                            .append(" (").append(connected.getName() != null ? connected.getName() : "Unnamed")
                            .append(")");
                } else {
                    sb.append("  --> (not connected)");
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    // Effects: returns a formatted string of ARP table
    private String toStringARP() {
        StringBuilder sb = new StringBuilder();
        sb.append("  ARP Table:\n");
        if (arpTable.isEmpty()) {
            sb.append("    (empty)\n");
        } else {
            for (Map.Entry<IPv4Address, MacAddress> entry : arpTable.entrySet()) {
                sb.append("    ").append(entry.getKey())
                        .append(" -> ").append(entry.getValue())
                        .append("\n");
            }
        }

        return sb.toString();
    }

    // Effects: returns a formatted string about this Node
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Node: ").append(name).append("\n");
        sb.append(toStringProtocolHandlers());
        sb.append(toStringInterfaces());
        sb.append(toStringARP());
        return sb.toString();
    }
}
