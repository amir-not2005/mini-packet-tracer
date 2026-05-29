package ui;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

// Represents the app's CLI that handles user input
public class NetworkConsole {
    private final NetworkController controller;
    private final Scanner scanner;
    private Map<String, CommandHandler> commands = new HashMap<>();

    // Requires: network controller
    // Modifies: this
    // Effects: initiates network console, scanner for user input, and registers
    // possible commands
    public NetworkConsole(NetworkController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);

        // register possible commands
        this.commands.put("save", new HandleSave());
        this.commands.put("load", new HandleLoad());
        this.commands.put("create", new HandleCreate());
        this.commands.put("remove", new HandleRemove());
        this.commands.put("help", new HandleHelp());
        this.commands.put("ping", new HandlePing());
        this.commands.put("show", new HandleShow());
        this.commands.put("list", new HandleList());
        this.commands.put("connect", new HandleConnect());
        this.commands.put("disconnect", new HandleDisconnect());

    }

    // Requires: network controller
    // Effects: launches the network console cli
    public void start() {
        System.out.println("=== Network Console ===");
        System.out.println("Type 'help' to see available commands.");
        System.out.println();

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                System.out.println("Exiting console...");
                break;
            }

            if (input.isEmpty()) {
                continue;
            }

            handleCommand(input);
        }
    }

    // Effects: calls controller's function to save the current network to json
    private class HandleSave implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            System.out.println("Saving to " + controller.getNetworkName() + ".json");
            try {
                controller.toJson();
            } catch (Exception e) {
                System.out.println("Could not save to file");
            }

        }
    }

    // Effects: calls controller's function to load the network with the given
    // filename into state
    private class HandleLoad implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            if (tokens.length < 2) {
                System.out.println("Usage: load <filename>");
                return;
            }
            try {
                controller.fromJson(tokens[1]);
            } catch (Exception e) {
                System.out.println("Could find your file");
            }

        }
    }

    // Effects: calls controller's function to create a new node
    private class HandleCreate implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            if (tokens.length < 3) {
                System.out.println("Usage: create <nodeType> <name>");
                System.out.println("Usage: create <computer/switch> <name>");
                return;
            }
            controller.addNode(tokens[1], tokens[2]);

        }

    }

    // Effects: calls controller's function to remove a node
    private class HandleRemove implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            if (tokens.length < 2) {
                System.out.println("Usage: remove <name>");
                return;
            }
            controller.removeNode(tokens[1]);

        }

    }

    // Effects: prints the list of possible commands
    private class HandleHelp implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            printHelp();
        }
    }

    // Effects: calls controller's function to list all devices
    private class HandleList implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            controller.listDevices();

        }
    }

    // Effects: calls controller's function to show details about given device
    private class HandleShow implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            if (tokens.length < 2) {
                System.out.println("Usage: show <deviceName>");
                return;
            }
            controller.showDevice(tokens[1]);

        }
    }

    // Effects: calls controller's function to ping from given pc to given ip
    // address
    private class HandlePing implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            if (tokens.length < 3) {
                System.out.println("Usage: ping <src> <ip address>");
                return;
            }
            controller.ping(tokens[1], tokens[2]);
        }

    }

    // Effects: calls controller's function to connect two interfaces
    private class HandleConnect implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            if (tokens.length < 3) {
                System.out.println("Usage: connect <deviceA>:<ifaceA> <deviceB>:<ifaceB>");
                return;
            }
            controller.connect(tokens[1], tokens[2]);

        }
    }

    // Effects: calls controller's function to disconnect two interfaces
    private class HandleDisconnect implements CommandHandler {

        @Override
        public void handle(String[] tokens, NetworkController controller) {
            if (tokens.length < 3) {
                System.out.println("Usage: disconnect <deviceA>:<ifaceA> <deviceB>:<ifaceB>");
                return;
            }
            controller.disconnect(tokens[1], tokens[2]);

        }
    }

    // Requires: controller
    // Effects: spits user input into tokens and gets the appropriate handler
    // function from the commands map and runs it
    private void handleCommand(String input) {
        String[] tokens = input.split("\\s+");
        String command = tokens[0].toLowerCase();

        // run the command
        commands.get(command).handle(tokens, controller);
    }

    // Effects: prints info about possible commands
    private void printHelp() {
        System.out.println("Available commands:");
        System.out.println("  save - save your network");
        System.out.println("  load <filename> - load your network");
        System.out.println("  help                                              - Show available commands");
        System.out.println("  create <nodeType> <name>                          - create a node");
        System.out.println("  remove <name>                                     - remove a node");
        System.out.println("  list                                              - List all devices");
        System.out
                .println("  show <deviceName>                                 - Show details about a specific device");
        System.out.println("  connect <deviceA>:<ifaceA> <deviceB>:<ifaceB>     - Connect two devices");
        System.out.println("  disconnect <deviceA>:<ifaceA> <deviceB>:<ifaceB>  - Disconnect two devices");
        System.out.println(
                "  ping <src> <ip address>                           - Simulate ping from one device to another");
        System.out.println("  exit / quit                                       - Exit the console");
    }

}
