package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import logging.Event;
import logging.EventLog;

// Represents the entire network by holding a list of nodes
public class Network {
    private String name;
    private List<Node> nodes;

    // Modifies: this
    // Effects: constructor - creates an instance of a network with the given name
    // and initializes an empty list of nodes
    public Network(String name) {
        this.name = name;
        this.nodes = new ArrayList<>();
    }

    // Requires: available nodeType
    // Modifies: this
    // Effects: if name is unique, adds a new node to this network; otherwise not
    public <T extends Node> T addNode(NodeType nodeType, String name) {
        Node newNode = null;

        List<String> nodeNames = nodes.stream()
                .map(Node::getName)
                .collect(Collectors.toList());

        if (!nodeNames.contains(name)) {
            switch (nodeType) {
                case COMPUTER:
                    newNode = new Computer(name);
                    break;
                case SWITCH:
                    newNode = new Switch(name);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported node type: " + nodeType);
            }
            nodes.add(newNode);
        }

        EventLog.getInstance().logEvent(new Event(nodeType + " " + name + " has been created"));

        return (T) newNode;
    }

    // Requires: node is in nodes
    // Modifies: this
    // Effects: deletes node from nodes
    public Node removeNode(String name) {
        Optional<Node> n = nodes.stream().filter(node -> node.getName().equals(name)).findFirst();
        if (n.isPresent()) {
            this.nodes.remove(n.get());
            EventLog.getInstance()
                    .logEvent(new Event(n.get().getNodeType() + " " + n.get().getName() + " has been removed"));
        }

        return n.orElse(null);
    }

    // Effects: true if given name is unique in list of nodes; false otherwise
    boolean isUniqueNodeName(String name) {
        Optional<Node> n = nodes.stream().filter(node -> node.getName().equals(name)).findFirst();
        return !(n.isPresent());
    }

    // Effects: returns name
    public String getName() {
        return name;
    }

    // Effects: returns nodes
    public List<Node> getNodes() {
        return nodes;
    }

    // Effects: return node by its name; otherise null
    public Node findNodeByName(String name) {
        for (Node node : nodes) {
            if (node.getName().equals(name)) {
                return node;
            }
        }

        return null;
    }

}
