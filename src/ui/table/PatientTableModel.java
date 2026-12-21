package ui.table;

import model.Patient;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class PatientTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Patient ID",
            "First Name",
            "Last Name",
            "Date of Birth",
            "Age",
            "NHS Number",
            "Gender",
            "Phone Number",
            "Email",
            "Address",
            "Postcode",
            "Emergency Contact Name",
            "Emergency Contact Phone",
            "Registration Date",
            "GP Surgery ID"
    };

    private List<Patient> patients;

    public PatientTableModel(List<Patient> patients) {
        this.patients = patients;
    }

    // ✅ allow refresh after file reload
    public void setPatients(List<Patient> patients) {
        this.patients = patients;
        fireTableDataChanged();
    }

    // ✅ needed for Edit/Delete selected
    public Patient getPatientAt(int rowIndex) {
        if (patients == null || rowIndex < 0 || rowIndex >= patients.size()) return null;
        return patients.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return patients == null ? 0 : patients.size();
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

        if (patients == null || rowIndex < 0 || rowIndex >= patients.size()) return "";

        Patient p = patients.get(rowIndex);

        return switch (columnIndex) {
            case 0 -> p.getId();
            case 1 -> p.getFirstName();
            case 2 -> p.getLastName();
            case 3 -> p.getDateOfBirth();
            case 4 -> p.getAge();
            case 5 -> p.getNhsNumber();
            case 6 -> p.getGender();
            case 7 -> p.getPhoneNumber();
            case 8 -> p.getEmail();
            case 9 -> p.getAddress();
            case 10 -> p.getPostcode();
            case 11 -> p.getEmergencyContactName();
            case 12 -> p.getEmergencyContactPhone();
            case 13 -> p.getRegistrationDate();
            case 14 -> p.getGpSurgeryId();
            default -> "";
        };
    }
}