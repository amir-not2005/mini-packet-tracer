package model;

// Represents an interface object with fields of addresses 
// and to which node this interface belongs to
// implements "physical" behavior like attach/detach/send/receive
public class Interface {
    private String name;
    private MacAddress macAddress;
    private IPv4Address ipAddress;
    private Node parent;
    private Interface ifaceB; // interface of attachment

    // Modifies: this
    // Effects: instantiate interface
    public Interface(String name, MacAddress macAddress, IPv4Address ipAddress, Node parent) {
        this.name = name;
        this.macAddress = macAddress;
        this.ipAddress = ipAddress;
        this.parent = parent;
        this.ifaceB = null;
    }

    // Required: ifaceB should exist and ifaceB should not be this
    // Modifies: this and ifaceB
    // Effects: this interface attaches to ifaceB and vice versa
    public void attach(Interface ifaceB) {
        ifaceB.ifaceB = this;
        this.ifaceB = ifaceB;
    }

    // Required: ifaceB not null
    // Modifies: this
    // Effects: detaches ifaceB
    public void detach() {
        ifaceB.ifaceB = null;
        this.ifaceB = null;
    }

    // Required: pkt has dst and src data
    // Effects: calls receive on the ifaceB interface. Returns true if dst match
    // with ifaceB and IfaceB exists
    public boolean send(Packet pkt) {
        boolean isSuccess = false;

        if (this.getIfaceB() != null) {
            isSuccess = this.getIfaceB().receive(pkt);
        }

        return isSuccess;
    }

    // Required: pkt has dst and src data
    // Effects: calls process packet on the Node. Returns true if src match with
    // ifaceB and IfaceB exists
    public boolean receive(Packet pkt) {
        boolean isSuccess = false;

        if (this.getIfaceB() != null) {
            isSuccess = this.getParent().handlePacket(this, pkt);
        }
        return isSuccess;
    }

    // Effects: returns name
    public String getName() {
        return this.name;
    }

    // Effects: returns mac address
    public MacAddress getMacAddress() {
        return this.macAddress;
    }

    // Effects: returns ip address
    public IPv4Address getIpAddress() {
        return this.ipAddress;
    }

    // Effects: returns parent node
    public Node getParent() {
        return this.parent;
    }

    // Effects: returns ifaceB
    public Interface getIfaceB() {
        return this.ifaceB;
    }

    // Modifies: this
    // Effects: sets ifaceB
    public void setIfaceB(Interface ifaceB) {
        this.ifaceB = ifaceB;
    }

    // Modifies: this
    // Effects: sets ip address
    public void setIpAddress(IPv4Address ipAddress) {
        this.ipAddress = ipAddress;
    }

    // Modifies: this
    // Effects: sets mac address
    public void setMacAddress(MacAddress macAddress) {
        this.macAddress = macAddress;
    }

}
