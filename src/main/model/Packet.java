package model;

// Represents a network packet with a basic internet packet header data
public class Packet {
    private IPv4Address srcIp;
    private IPv4Address dstIp;
    private MacAddress srcMac;
    private MacAddress dstMac;
    private ProtocolType protocolType;
    private String payload;

    // Requires: ip and mac addresses of the right format
    // Modifies: this
    // Effect: initiates a Packet
    public Packet(IPv4Address srcIp, IPv4Address dstIp, MacAddress srcMac, MacAddress dstMac, ProtocolType protocolType,
            String payload) {
        this.srcIp = srcIp;
        this.dstIp = dstIp;
        this.srcMac = srcMac;
        this.dstMac = dstMac;
        this.protocolType = protocolType;
        this.payload = payload;
    }

    // Effects: returns protocol
    public ProtocolType getProtocolType() {
        return protocolType;
    }

    // Effects: returns dst mac
    public MacAddress getDstMac() {
        return dstMac;
    }

    // Effects: returns src mac
    public MacAddress getSrcMac() {
        return srcMac;
    }

    // Effects: returns src ip
    public IPv4Address getSrcIp() {
        return srcIp;
    }

    // Effects: returns dst ip
    public void setDstIp(IPv4Address dstIp) {
        this.dstIp = dstIp;
    }

    // Modifies: this
    // Effects: changes dst mac
    public void setDstMac(MacAddress dstMac) {
        this.dstMac = dstMac;
    }

    // Effects: return payload
    public String getPayload() {
        return payload;
    }

    // Effects: returns dst ip
    public IPv4Address getDstIp() {
        return dstIp;
    }

    // Modifies: this
    // Effects: changes this src ip
    public void setSrcIp(IPv4Address srcIp) {
        this.srcIp = srcIp;
    }

    // Modifies: this
    // Effects: changes this src mac
    public void setSrcMac(MacAddress srcMac) {
        this.srcMac = srcMac;
    }

    // Modifies: this
    // Effects: changes this protocol type
    public void setProtocolType(ProtocolType protocolType) {
        this.protocolType = protocolType;
    }

    // Modifies: this
    // Effects: changes this payload
    public void setPayload(String payload) {
        this.payload = payload;
    }
}
