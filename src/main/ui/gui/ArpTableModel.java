package ui.gui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

// Swing ARP table model that contains the columns IP and MAC
public class ArpTableModel extends AbstractTableModel {

    private final String[] columnNames = { "IP Address", "MAC Address" };
    private final List<ArpEntry> arpEntries = new ArrayList<>();

    // Arp Entry to hold ip and mac addresses
    public static class ArpEntry {
        private String ip;
        private String mac;

        public ArpEntry(String ip, String mac) {
            this.ip = ip;
            this.mac = mac;
        }
    }

    // Effects: row size
    @Override
    public int getRowCount() {
        return arpEntries.size();
    }

    // Effects: column size
    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    // Effects: column name
    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    // Effects: value at row;column
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        ArpEntry entry = arpEntries.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return entry.ip;
            case 1:
                return entry.mac;
            default:
                return null;
        }
    }

    // Effects: update arp table model
    public void setArpEntries(List<ArpEntry> entries) {
        arpEntries.clear();
        arpEntries.addAll(entries);
        fireTableDataChanged();
    }

    // Effects: add to arp table model
    public void addEntry(ArpEntry entry) {
        arpEntries.add(entry);
        fireTableRowsInserted(arpEntries.size() - 1, arpEntries.size() - 1);
    }

    // Effects: clear arp table model
    public void clear() {
        arpEntries.clear();
        fireTableDataChanged();
    }

    public String[] getColumnNames() {
        return columnNames;
    }

    public List<ArpEntry> getArpEntries() {
        return arpEntries;
    }
}
