package ui.gui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import model.Node;

// Swing node table model that stores nodes
public class NodeTableModel extends AbstractTableModel {

    private ArrayList<Node> nodes;

    // Effects: Construvtor Initialize nodes list to emppty
    public NodeTableModel() {
        this.nodes = new ArrayList<>();
    }

    // Effects: updates the node table
    public void setNodes(ArrayList<Node> nodes) {
        this.nodes = nodes;
        fireTableDataChanged();
    }

    public Node getNode(int row) {
        return nodes.get(row);
    }

    @Override
    public int getRowCount() {
        return nodes.size();
    }

    @Override
    public int getColumnCount() {
        return 4; // Name, Type, IP, MAC
    }

    @Override
    public String getColumnName(int column) {
        switch (column) {
            case 0:
                return "Name";
            case 1:
                return "Type";
            case 2:
                return "IP";
            case 3:
                return "MAC";
            default:
                return "";
        }
    }

    // Effects: gets value at row;index. Fetches mac and ip addresses.
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Node node = nodes.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return node.getName();
            case 1:
                return node.getNodeType().toString();
            case 2:
                // Return first interface IP if exists
                if (!node.getInterfaces().isEmpty() && node.getInterfaces().get(0).getIpAddress() != null) {
                    return node.getInterfaces().get(0).getIpAddress().toString();
                } else {
                    return "-";
                }
            case 3:
                // Return first interface MAC if exists
                if (!node.getInterfaces().isEmpty() && node.getInterfaces().get(0).getMacAddress() != null) {
                    return node.getInterfaces().get(0).getMacAddress().toString();
                } else {
                    return "-";
                }
            default:
                return "";
        }
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}
