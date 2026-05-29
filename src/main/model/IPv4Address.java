package model;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

// Represents an IP address, storing all assignedIPs as class field
// implements generation of unique ip addresses and validation.
public class IPv4Address {
    private static final Set<String> assignedIPs = new HashSet<>();
    private final String ip;

    // Modifies: this
    // Effects: Constructor - generates random unique ip address and adds to set of
    // assigned ips
    public IPv4Address() {
        this.ip = generateUniqueIp();
    }

    // Modifies: this
    // Effects: Constructor - validates the given ip address. If unique and valid
    // ip, add to the set of assigned ips; otherwise ip address is null.
    public IPv4Address(String ip) {
        if (IPv4Address.isValid(ip)) { // TODO: don't use for generating ip with given ip (string)! Fix every
                                       // implementation of IP to use String addressing instead of passing objects
            this.ip = ip;
            assignedIPs.add(ip);
        } else {
            this.ip = null;
        }
    }

    // Modifies: this
    // Effects: generates a unique and valid ip address
    private String generateUniqueIp() {
        Random rand = new Random();
        String candidate;
        do {
            candidate = String.format("192.168.%d.%d", rand.nextInt(256), rand.nextInt(256));
        } while (assignedIPs.contains(candidate));
        assignedIPs.add(candidate);
        return candidate;
    }

    // Effects: validates an ip address and returns true if ok; otherwise false
    public static boolean isValid(String ip) {
        if (ip == null) {
            return false;
        }
        String regex = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}"
                + "(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";
        return Pattern.matches(regex, ip);
    }

    // Effects: returns this ip address
    @Override
    public String toString() {
        return ip;
    }

    // Effects: returns the list of assigned ips (for debugging)
    public static final Set<String> getAssignedIPs() {
        return assignedIPs;
    }

    // Modifies: this
    // Effects: clears set of assigned macs
    public static final void resetAssignedIPs() {
        assignedIPs.clear();
    }
}
