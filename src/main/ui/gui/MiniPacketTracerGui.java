package ui.gui;

import model.Node;
import model.NodeType;
import ui.NetworkController;

import javax.swing.*;

import logging.EventLog;
import logging.LogPrinter;

import java.awt.*;
import java.util.ArrayList;

// The main GUI Layout
public class MiniPacketTracerGui {

    private JFrame frame;
    private JTable nodeTable;
    private JTable interfaceTable;
    private JTable arpTable;
    private JPanel canvasPanel;

    private NodeTableModel nodeModel;
    private InterfaceTableModel ifaceModel;
    private ArpTableModel arpModel;

    private Image pcIcon;
    private Image switchIcon;

    private model.Node selectedNode = null;

    private boolean connectMode = false;
    private boolean disconnectMode = false;
    private InterfaceTableModel.Interface firstInterface = null;

    private boolean pingMode = false;
    private model.Node firstPingPC = null;

    private NetworkController controller;

    // The main GUI interface which stores all components and uses controller for
    // backend
    public MiniPacketTracerGui(NetworkController controller) {
        this.controller = controller;

        pcIcon = new ImageIcon("src/main/ui/gui/icons/pc.png").getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
        switchIcon = new ImageIcon("src/main/ui/gui/icons/switch.png").getImage().getScaledInstance(60, 60,
                Image.SCALE_SMOOTH);

        initialize();
        refreshNodeTable();
    }

    // Effects: initializes the main GUI
    private void initialize() {
        setupFrame();
        setupMenuBar();
        setupLeftPanel();
        setupCanvas();
        frame.setVisible(true);

        // Effects: handles quit requests (window close, Cmd+Q, Alt+F4)
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int result = JOptionPane.showConfirmDialog(
                        frame,
                        "Do you want to quit the application?",
                        "Quit",
                        JOptionPane.YES_NO_OPTION);

                if (result == JOptionPane.YES_OPTION) {
                    System.out.println(LogPrinter.getInstance().logPrint());
                    System.exit(0);

                }
            }
        });

    }

    // Effects: Setup the frame
    private void setupFrame() {
        frame = new JFrame("Mini Packet Tracer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 600);
        frame.setLayout(new BorderLayout());
    }

    // Effects: setup menu bar with tools
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.add(createLoadMenuItem());
        fileMenu.add(createSaveMenuItem());

        JMenu toolsMenu = new JMenu("Tools");
        toolsMenu.add(createConnectMenuItem());
        toolsMenu.add(createDisconnectMenuItem());
        toolsMenu.add(createPingMenuItem());

        menuBar.add(fileMenu);
        menuBar.add(toolsMenu);
        frame.setJMenuBar(menuBar);
    }

    // Effects: event listener to load tool
    private JMenuItem createLoadMenuItem() {
        JMenuItem load = new JMenuItem("Load");
        load.addActionListener(e -> handleLoad());
        return load;
    }

    // Effects: event listener to save tool
    private JMenuItem createSaveMenuItem() {
        JMenuItem save = new JMenuItem("Save");
        save.addActionListener(e -> handleSave());
        return save;
    }

    // Effects: event listener to connect tool
    private JMenuItem createConnectMenuItem() {
        JMenuItem item = new JMenuItem("Connect");
        item.addActionListener(e -> {
            clearSelection();
            connectMode = true;
            firstInterface = null;
            JOptionPane.showMessageDialog(frame, "Connect mode enabled. Select first interface.");
        });
        return item;
    }

    // Effects: event listener to disconnect tool
    private JMenuItem createDisconnectMenuItem() {
        JMenuItem item = new JMenuItem("Disconnect");
        item.addActionListener(e -> {
            clearSelection();
            disconnectMode = true;
            firstInterface = null;
            JOptionPane.showMessageDialog(frame, "Disconnect mode enabled. Click interface to disconnect.");
        });
        return item;
    }

    // Effects: event listener to ping tool
    private JMenuItem createPingMenuItem() {
        JMenuItem ping = new JMenuItem("Ping");
        ping.addActionListener(e -> {
            clearSelection();
            pingMode = true;
            firstPingPC = null;
            JOptionPane.showMessageDialog(frame, "Ping mode enabled. Select source PC.");
        });
        return ping;
    }

    // Effects: handle load that loads the chosen file using networkJsonMapper
    private void handleLoad() {
        try {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                controller.fromJson(chooser.getSelectedFile().getAbsolutePath());
                clearSelection();
                refreshNodeTable();
                JOptionPane.showMessageDialog(frame, "Network loaded successfully!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Failed to load: " + ex.getMessage());
        }
    }

    // Effects: save the current network to /data folder
    private void handleSave() {
        try {
            controller.toJson();
            JOptionPane.showMessageDialog(frame, "Network saved successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Failed to save: " + ex.getMessage());
        }
    }

    // Effects: set up the left panel of GUI
    private void setupLeftPanel() {
        JPanel left = new JPanel(new BorderLayout());

        nodeModel = new NodeTableModel();
        nodeTable = new JTable(nodeModel);
        setupNodeSelection();

        ifaceModel = new InterfaceTableModel();
        interfaceTable = new JTable(ifaceModel);
        setupInterfaceClicks();

        arpModel = new ArpTableModel();
        arpTable = new JTable(arpModel);

        JPanel tables = new JPanel(new GridLayout(3, 1));
        tables.add(buildNodePanel());
        tables.add(buildScroll("Interfaces", interfaceTable));
        tables.add(buildScroll("ARP Table", arpTable));

        left.add(tables, BorderLayout.CENTER);
        frame.add(left, BorderLayout.WEST);
    }

    // Effects: set up the node panel
    private JPanel buildNodePanel() {
        JScrollPane scroll = buildScroll("Nodes", nodeTable);

        JButton add = new JButton("Add Node");
        add.addActionListener(e -> handleAddNode());

        JButton delete = new JButton("Delete Node");
        delete.addActionListener(e -> handleDeleteNode());

        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(delete);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    // Effects: add the scrolling mechanism
    private JScrollPane buildScroll(String title, JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        return scroll;
    }

    // Effects: setup the main canvas where chosen nodes will be displayed
    private void setupCanvas() {
        canvasPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawNodeOnCanvas(g);
            }
        };
        canvasPanel.setBackground(Color.WHITE);
        canvasPanel.setBorder(BorderFactory.createTitledBorder("Network Canvas"));
        frame.add(canvasPanel, BorderLayout.CENTER);
    }

    // Effects: draw the chosen node on canvas
    private void drawNodeOnCanvas(Graphics g) {
        if (selectedNode == null) {
            return;
        }

        int w = getCanvasWidth();
        int h = getCanvasHeight();

        int iconW = isPC(selectedNode) ? 50 : 60;
        int iconH = iconW;

        int x = (w - iconW) / 2;
        int y = (h - iconH) / 2;

        g.drawImage(isPC(selectedNode) ? pcIcon : switchIcon, x, y, null);
        g.drawString(selectedNode.getName(), x, y + iconH + 15);
    }

    // Effects: checks if the current node is pc
    private boolean isPC(Node n) {
        return n.getNodeType() == NodeType.COMPUTER;
    }

    // Effects: returns the canvas width
    private int getCanvasWidth() {
        return canvasPanel.getWidth();
    }

    // Effects: returns the canvas hight
    private int getCanvasHeight() {
        return canvasPanel.getHeight();
    }

    // Effects: node selection mechanism that changes states for the tools
    private void setupNodeSelection() {
        nodeTable.getSelectionModel().addListSelectionListener(e -> {
            int row = nodeTable.getSelectedRow();
            if (row < 0) {
                return;
            }

            String name = (String) nodeModel.getValueAt(row, 0);
            Node node = controller.getNetwork().findNodeByName(name);

            if (pingMode) {
                handlePingSelection(node);
            } else {
                selectedNode = node;
                refreshInterfaceAndARP(node);
                canvasPanel.repaint();
            }
        });
    }

    // Effects: handle ping tool functionality. Needs two PCs, doesn't work with
    // switches
    private void handlePingSelection(Node node) {
        if (node.getNodeType() != NodeType.COMPUTER) {
            JOptionPane.showMessageDialog(frame, "Only PCs can be selected for ping.");
            return;
        }

        if (firstPingPC == null) {
            firstPingPC = node;
            JOptionPane.showMessageDialog(frame, "Source PC selected. Now select destination PC.");
        } else {
            controller.ping(firstPingPC.getName(),
                    node.getInterfaces().get(0).getIpAddress().toString());

            refreshInterfaceAndARP(firstPingPC);
            refreshInterfaceAndARP(node);

            pingMode = false;
            firstPingPC = null;
            JOptionPane.showMessageDialog(frame, "Ping ended!");
        }
    }

    // Effects: setup the mouse listener click event
    private void setupInterfaceClicks() {
        interfaceTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                handleInterfaceClick();
            }
        });
    }

    // Effects: handles the interface table click event to be able to select
    // multiple interfaces and keep them in memory
    private void handleInterfaceClick() {
        int row = interfaceTable.getSelectedRow();
        if (row < 0 || selectedNode == null) {
            return;
        }

        InterfaceTableModel.Interface iface = ifaceModel.getInterface(row);

        if (disconnectMode) {
            handleDisconnectClick(iface);
        } else if (connectMode) {
            handleConnectClick(iface);
        }
    }

    // Effects: handle the disconnect tool by selecting the interface from the
    // interface table of a specific node
    private void handleDisconnectClick(InterfaceTableModel.Interface iface) {
        try {
            model.Interface backend = selectedNode.findInterfaceByName(iface.getName());
            if (backend == null || backend.getIfaceB() == null) {
                JOptionPane.showMessageDialog(frame, "Interface is not connected.");
                return;
            }

            model.Interface peer = backend.getIfaceB();
            String a = backend.getName().split("_")[0] + ":" + backend.getName();
            String b = peer.getName().split("_")[0] + ":" + peer.getName();

            controller.disconnect(a, b);

            iface.setConnection("");
            ifaceModel.fireTableDataChanged();
            JOptionPane.showMessageDialog(frame, "Disconnected successfully!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Failed to disconnect: " + ex.getMessage());
        }

        disconnectMode = false;
    }

    // Effects: handles the connect tool by keping track of the first interface and
    // second interface then connecting them
    private void handleConnectClick(InterfaceTableModel.Interface iface) {
        if (firstInterface == null) {
            firstInterface = iface;
            JOptionPane.showMessageDialog(frame, "First interface selected. Select second interface.");
            return;
        }

        try {
            String a = firstInterface.getName().split("_")[0] + ":" + firstInterface.getName();
            String b = iface.getName().split("_")[0] + ":" + iface.getName();

            controller.connect(a, b);

            firstInterface.setConnection(b);
            iface.setConnection(a);
            ifaceModel.fireTableDataChanged();
            JOptionPane.showMessageDialog(frame, "Interfaces connected!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Failed to connect: " + ex.getMessage());
        }

        firstInterface = null;
        connectMode = false;
    }

    // Effects: handles add node by prompting to select switch or node to be added
    // and updates the node model and backend
    private void handleAddNode() {
        String name = JOptionPane.showInputDialog(frame, "Enter node name:");
        if (name == null || name.isEmpty()) {
            return;
        }

        String[] types = { "Computer", "Switch" };
        String type = (String) JOptionPane.showInputDialog(frame, "Select node type:",
                "Node Type", JOptionPane.PLAIN_MESSAGE, null, types, types[0]);
        if (type == null) {
            return;
        }

        controller.addNode(type, name);
        refreshNodeTable();
    }

    // Effects: handles the delete node functionality by deleting the currently
    // seelected node
    private void handleDeleteNode() {
        int row = nodeTable.getSelectedRow();
        if (row < 0) {
            return;
        }

        String nodeName = (String) nodeModel.getValueAt(row, 0);
        controller.removeNode(nodeName);

        selectedNode = null;
        refreshNodeTable();

        ifaceModel.setInterfaces(new ArrayList<>());
        arpModel.clear();
        canvasPanel.repaint();
    }

    // Effects: updates the node table by fetching data from backend
    private void refreshNodeTable() {
        ArrayList<Node> nodes = new ArrayList<>(controller.getNetwork().getNodes());
        nodeModel.setNodes(nodes);
    }

    // Effects: refreshes the states of the GUI that are used by different tools
    private void clearSelection() {
        selectedNode = null;
        nodeTable.clearSelection();
        ifaceModel.setInterfaces(new ArrayList<>());
        arpModel.clear();
        canvasPanel.repaint();
    }

    // Effects: updates the arp table by fetching data from backend
    private void refreshInterfaceAndARP(Node node) {
        ArrayList<InterfaceTableModel.Interface> ifaces = new ArrayList<>();
        for (model.Interface backend : node.getInterfaces()) {
            InterfaceTableModel.Interface iface = new InterfaceTableModel.Interface(backend.getName());

            if (backend.getIfaceB() != null) {
                iface.setConnection(
                        backend.getName() + ":" + backend.getIfaceB().getName());
            }
            ifaces.add(iface);
        }
        ifaceModel.setInterfaces(ifaces);

        ArrayList<ArpTableModel.ArpEntry> arpEntries = new ArrayList<>();
        node.getArpTable()
                .forEach((ip, mac) -> arpEntries.add(new ArpTableModel.ArpEntry(ip.toString(), mac.toString())));
        arpModel.setArpEntries(arpEntries);
    }
}
