package ui.table;

import model.Prescription;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class PrescriptionTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Prescription ID", "Patient ID", "Clinician ID", "Appointment ID",
            "Prescription Date", "Medication", "Dosage", "Frequency", "Duration (days)",
            "Quantity", "Instructions", "Pharmacy", "Status", "Issue Date", "Collection Date"
    };

    private List<Prescription> prescriptions;

    public PrescriptionTableModel(List<Prescription> prescriptions) {
        this.prescriptions = prescriptions;
    }

    public void setPrescriptions(List<Prescription> prescriptions) {
        this.prescriptions = prescriptions;
        fireTableDataChanged();
    }

    // ✅ Useful later (Delete/Edit Selected)
    public Prescription getPrescriptionAt(int rowIndex) {
        if (prescriptions == null || rowIndex < 0 || rowIndex >= prescriptions.size()) return null;
        return prescriptions.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return prescriptions == null ? 0 : prescriptions.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length; // 15 columns
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    // ✅ Explicitly read-only (consistent with other tables)
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {

        if (prescriptions == null || rowIndex < 0 || rowIndex >= prescriptions.size()) return "";

        Prescription p = prescriptions.get(rowIndex);

        return switch (columnIndex) {
            case 0 -> p.getPrescriptionId();
            case 1 -> p.getPatientId();
            case 2 -> p.getClinicianId();
            case 3 -> p.getAppointmentId();
            case 4 -> p.getPrescriptionDate();
            case 5 -> p.getMedicationName();
            case 6 -> p.getDosage();
            case 7 -> p.getFrequency();
            case 8 -> p.getDurationDays();
            case 9 -> p.getQuantity();
            case 10 -> p.getInstructions();
            case 11 -> p.getPharmacyName();
            case 12 -> p.getStatus();
            case 13 -> p.getIssueDate();
            case 14 -> p.getCollectionDate();
            default -> "";
        };
    }
}