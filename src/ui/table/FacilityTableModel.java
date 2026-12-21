package ui.table;

import model.Facility;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class FacilityTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Facility ID", "Name", "Type", "Address", "Postcode", "Phone", "Email"
    };

    private List<Facility> facilities;

    public FacilityTableModel(List<Facility> facilities) {
        this.facilities = facilities;
    }

    public void setFacilities(List<Facility> facilities) {
        this.facilities = facilities;
        fireTableDataChanged();
    }

    // ✅ optional helper (useful later)
    public Facility getFacilityAt(int rowIndex) {
        if (facilities == null || rowIndex < 0 || rowIndex >= facilities.size()) return null;
        return facilities.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return facilities == null ? 0 : facilities.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    // ✅ Explicitly read-only
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {

        if (facilities == null || rowIndex < 0 || rowIndex >= facilities.size()) return "";

        Facility f = facilities.get(rowIndex);

        return switch (columnIndex) {
            case 0 -> f.getFacilityId();
            case 1 -> f.getName();
            case 2 -> f.getType();
            case 3 -> f.getAddress();
            case 4 -> f.getPostcode();
            case 5 -> f.getPhone();
            case 6 -> f.getEmail();
            default -> "";
        };
    }
}