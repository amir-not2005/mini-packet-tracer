package persistence;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import logging.Event;
import logging.EventLog;
import model.IPv4Address;
import model.Interface;
import model.MacAddress;
import model.Network;
import model.Node;
import model.NodeType;

// Represents a translator from program state to json and vice versa
public class NetworkJsonMapper {

    // Modifies: network
    // Effects: creates nodes from json
    public static void fromJsonCreateNodes(Network network, JSONArray nodesArray) {
        // 1. create nodes
        for (int i = 0; i < nodesArray.length(); i++) {
            JSONObject nodeJson = nodesArray.getJSONObject(i);
            NodeType type = NodeType.valueOf(nodeJson.getString("nodeType"));
            String name = nodeJson.getString("name");
            network.addNode(type, name);
        }
    }

    // Modifies: network
    // Effects: creates interfaces from json
    public static Map<String, String> fromJsonCreateInterfaces(Network network, JSONArray nodesArray) {
        // 2. create interfaces
        Map<String, String> ifaceBMap = new HashMap<>();
        for (int i = 0; i < nodesArray.length(); i++) {
            JSONObject nodeJson = nodesArray.getJSONObject(i);
            Node node = network.getNodes().get(i);

            JSONArray ifaceArray = nodeJson.getJSONArray("interfaces");

            // assign MAC, IP, and collect ifaceB references
            for (int j = 0; j < ifaceArray.length(); j++) {
                JSONObject ifaceJson = ifaceArray.getJSONObject(j);
                Interface iface = node.getInterfaces().get(j); // use pre-created interface

                // restore MAC and IP
                iface.setMacAddress(new MacAddress(ifaceJson.getString("macAddress")));
                String ipStr = ifaceJson.optString("ipAddress", null);
                if (ipStr != null && !ipStr.isEmpty()) {
                    iface.setIpAddress(new IPv4Address(ipStr));
                }

                // keep track of ifaceB by name for later
                String ifaceBName = ifaceJson.optString("ifaceBName", null);
                if (ifaceBName != null && !ifaceBName.equals("null")) {
                    ifaceBMap.put(iface.getName(), ifaceBName); // map current iface -> ifaceB name
                }
            }
        }
        return ifaceBMap;
    }

    // Modifies: network
    // Effects: creates connected ifaces from json
    public static void fromJsonIfaceB(Network network, JSONArray nodesArray, Map<String, String> ifaceBMap) {
        // 3. ifacebs
        Map<String, Interface> ifaceMap = new HashMap<>();
        for (Node node : network.getNodes()) {
            for (Interface iface : node.getInterfaces()) {
                ifaceMap.put(iface.getName(), iface);
            }
        }

        for (Node node : network.getNodes()) {
            for (Interface iface : node.getInterfaces()) {
                String ifaceBName = ifaceBMap.get(iface.getName());
                if (ifaceBName != null && ifaceMap.containsKey(ifaceBName)) {
                    iface.setIfaceB(ifaceMap.get(ifaceBName));
                }
            }
        }
    }

    // Modifies: network
    // Effects: updates nodes arp table from json
    public static void fromJsonARP(Network network, JSONArray nodesArray) {
        // 4. arps
        for (int i = 0; i < nodesArray.length(); i++) {
            JSONObject nodeJson = nodesArray.getJSONObject(i);
            Node node = network.getNodes().get(i);
            JSONObject arpJson = nodeJson.getJSONObject("arpTable");
            for (String ipStr : arpJson.keySet()) {
                node.putIntoArpTable(new IPv4Address(ipStr), new MacAddress(arpJson.getString(ipStr)));
            }
        }
    }

    // Requires: filepath to json file that holds project's state
    // Modifies: entire state of the project (all classes that hold data)
    // Effects: reads the given json file and recreates the project's state
    public static Network fromJson(String filepath) throws Exception {
        FileReader reader = new FileReader(filepath);
        char[] buffer = new char[(int) new java.io.File(filepath).length()];
        reader.read(buffer);
        reader.close();

        String text = new String(buffer);
        JSONObject json = new JSONObject(text);

        // clear MAC/IP sets to avoid conflicts
        MacAddress.resetAssignedMacs();
        IPv4Address.resetAssignedIPs();

        Network network = new Network(filepath.split(".json")[0]);
        JSONArray nodesArray = json.getJSONArray("nodes");

        fromJsonCreateNodes(network, nodesArray);
        Map<String, String> ifaceBMap = fromJsonCreateInterfaces(network, nodesArray);
        fromJsonIfaceB(network, nodesArray, ifaceBMap);
        fromJsonARP(network, nodesArray);

        EventLog.getInstance().logEvent(new Event("Network" + " has been loaded from " + filepath));

        return network;
    }

    // Requires: json and filepath
    // Modifies: json file
    // Effects: if file path is valid, writes to json file with given json
    public static void writeToJson(JSONObject json, String filepath) throws Exception {
        try (FileWriter writer = new FileWriter(filepath)) {
            writer.write(json.toString(4));
            EventLog.getInstance().logEvent(new Event("json " + filepath + " has been saved"));
        }
    }

    // Requires: network
    // Effects: creates or edits json file that stores project's state
    public static void toJson(Network network, String filepath) throws Exception {
        JSONObject json = new JSONObject();
        JSONArray nodesArray = new JSONArray();

        for (Node node : network.getNodes()) {
            JSONObject nodeJson = new JSONObject();
            nodeJson.put("name", node.getName());
            nodeJson.put("nodeType", node.getNodeType().toString());

            // interfaces
            JSONArray ifaceArray = new JSONArray();
            for (Interface iface : node.getInterfaces()) {
                JSONObject ifaceJson = new JSONObject();
                ifaceJson.put("name", iface.getName());
                ifaceJson.put("macAddress", iface.getMacAddress().toString());
                ifaceJson.put("ipAddress", iface.getIpAddress() != null ? iface.getIpAddress().toString() : "");
                ifaceJson.put("ifaceBName", iface.getIfaceB() != null ? iface.getIfaceB().getName() : JSONObject.NULL);
                ifaceArray.put(ifaceJson);
            }
            nodeJson.put("interfaces", ifaceArray);

            // ARP table
            JSONObject arpJson = new JSONObject();
            node.getArpTable().forEach((ip, mac) -> arpJson.put(ip.toString(), mac.toString()));
            nodeJson.put("arpTable", arpJson);

            nodesArray.put(nodeJson);
        }

        json.put("nodes", nodesArray);
        writeToJson(json, filepath);
    }
}