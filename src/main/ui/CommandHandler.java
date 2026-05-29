package ui;

// Represents a CLI command handler
public interface CommandHandler {

    // Effects: handle function for each cli command
    void handle(String[] tokens, NetworkController controller);
}
