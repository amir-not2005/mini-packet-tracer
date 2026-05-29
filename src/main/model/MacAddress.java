package model;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

// Represents a MAC address, storing all assignedMACs as class field
// implements generation of unique mac addresses and validation.
public class MacAddress {
    private static final Set<String> assignedMacs = new HashSet<>();
    private final String mac;

    // Modifies: this
    // Effects: Constructor - generates random unique mac address and adds to set of
    // assigned macs
    public MacAddress() {
        this.mac = generateUniqueMac();
    }

    // Modifies: this
    // Effects: Constructor - validates the given mac address. If unique and valid
    // mac, add to the set of assigned macs; otherwise mac address is null.
    public MacAddress(String mac) {
        if (MacAddress.isValid(mac) && !(assignedMacs.contains(mac))) {
            this.mac = mac;
            assignedMacs.add(mac);
        } else {
            this.mac = null;
        }
    }

    // Modifies: this
    // Effects: generates a unique and valid mac address
    private String generateUniqueMac() {
        Random rand = new Random();
        String candidate;
        do {
            candidate = String.format("%02X:%02X:%02X:%02X:%02X:%02X",
                    rand.nextInt(256), rand.nextInt(256), rand.nextInt(256),
                    rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
        } while (assignedMacs.contains(candidate));
        assignedMacs.add(candidate);
        return candidate;
    }

    // Effects: validates a mac address and returns true if ok; otherwise false
    public static boolean isValid(String mac) {
        if (mac == null) {
            return false;
        }
        String regex = "^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$";
        return Pattern.matches(regex, mac);
    }

    // Effects: returns this mac address
    @Override
    public String toString() {
        return mac;
    }

    // Effects: returns the list of assigned macs (for debugging)
    public static final Set<String> getAssignedMacs() {
        return assignedMacs;
    }

    // Modifies: this
    // Effects: clears set of assigned macs
    public static final void resetAssignedMacs() {
        assignedMacs.clear();
    }
}
