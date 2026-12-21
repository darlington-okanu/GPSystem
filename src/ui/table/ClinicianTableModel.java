package ui.table;

import model.Clinician;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class ClinicianTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Clinician ID","First Name","Last Name","Title","Speciality",
            "GMC No","Phone","Email","Workplace ID","Workplace Type",
            "Employment Status","Start Date"
    };

    private List<Clinician> clinicians;

    public ClinicianTableModel(List<Clinician> clinicians) {
        this.clinicians = clinicians;
    }

    public void setClinicians(List<Clinician> clinicians) {
        this.clinicians = clinicians;
        fireTableDataChanged();
    }

    // ✅ optional helper (useful later)
    public Clinician getClinicianAt(int rowIndex) {
        if (clinicians == null || rowIndex < 0 || rowIndex >= clinicians.size()) return null;
        return clinicians.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return clinicians == null ? 0 : clinicians.size();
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

        if (clinicians == null || rowIndex < 0 || rowIndex >= clinicians.size()) return "";

        Clinician c = clinicians.get(rowIndex);

        return switch (columnIndex) {
            case 0 -> c.getClinicianId();
            case 1 -> c.getFirstName();
            case 2 -> c.getLastName();
            case 3 -> c.getTitle();
            case 4 -> c.getSpeciality();
            case 5 -> c.getGmcNumber();
            case 6 -> c.getPhoneNumber();
            case 7 -> c.getEmail();
            case 8 -> c.getWorkplaceId();
            case 9 -> c.getWorkplaceType();
            case 10 -> c.getEmploymentStatus();
            case 11 -> c.getStartDate();
            default -> "";
        };
    }
}