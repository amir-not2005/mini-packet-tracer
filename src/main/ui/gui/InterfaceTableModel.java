package ui.gui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;

// Swing Interface table model that contains the columns name and connections
public class InterfaceTableModel extends AbstractTableModel {

    // Class that reflects the interface used in backend
    public static class Interface {
        private String name;
        private String connection; // NodeName:InterfaceName or empty

        // constructor having name and connection
        public Interface(String name) {
            this.name = name;
            this.connection = "";
        }

        public String getName() {
            return name;
        }

        public String getConnection() {
            return connection;
        }

        public void setConnection(String connection) {
            this.connection = connection;
        }
    }

    private ArrayList<Interface> interfaces;

    // Effects: clears the interfaces
    public InterfaceTableModel() {
        this.interfaces = new ArrayList<>();
    }

    public void setInterfaces(ArrayList<Interface> interfaces) {
        this.interfaces = interfaces;
        fireTableDataChanged();
    }

    public Interface getInterface(int row) {
        return interfaces.get(row);
    }

    @Override
    public int getRowCount() {
        return interfaces.size();
    }

    // Const numner of columns = 2
    @Override
    public int getColumnCount() {
        return 2; // Name + Connection
    }

    @Override
    public String getColumnName(int column) {
        return column == 0 ? "Interface" : "Connection";
    }

    // Effects: get value at row;column
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Interface iface = interfaces.get(rowIndex);
        if (columnIndex == 0) {
            return iface.getName();
        } else {
            return iface.getConnection();
        }
    }

    // Makes cell non-editable
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}
