package ui;

import javax.swing.SwingUtilities;

import model.Network;
import ui.gui.MiniPacketTracerGui;

// Main launches the app
public class Main {

    // Effects: launches the CLI
    public static void main(String[] args) throws Exception {
        // CLI
        // Network network = new Network("net1");
        // NetworkController controller = new NetworkController(network);
        // NetworkConsole console = new NetworkConsole(controller);
        // console.start();

        // GUI
        NetworkController controller = new NetworkController(new model.Network("MyNetwork"));
        SwingUtilities.invokeLater(() -> new MiniPacketTracerGui(controller));

    }
}
