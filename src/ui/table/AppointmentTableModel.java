package ui.table;

import model.Appointment;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class AppointmentTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Appointment ID", "Patient ID", "Clinician ID", "Facility ID",
            "Date", "Time", "Duration", "Type", "Status", "Reason", "Notes",
            "Created", "Last Modified"
    };

    private List<Appointment> appointments;

    public AppointmentTableModel(List<Appointment> appointments) {
        // never keep a null list (prevents random UI crashes)
        this.appointments = (appointments == null) ? new ArrayList<>() : appointments;
    }

    public void setAppointments(List<Appointment> appointments) {
        this.appointments = (appointments == null) ? new ArrayList<>() : appointments;
        fireTableDataChanged();
    }

    // ✅ Useful for Delete Selected / Edit Selected
    public Appointment getAppointmentAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= getRowCount()) return null;
        return appointments.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return appointments.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return (column >= 0 && column < columns.length) ? columns[column] : "";
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Appointment a = getAppointmentAt(rowIndex);
        if (a == null) return "";

        return switch (columnIndex) {
            case 0 -> a.getAppointmentId();
            case 1 -> a.getPatientId();
            case 2 -> a.getClinicianId();
            case 3 -> a.getFacilityId();
            case 4 -> a.getAppointmentDate();
            case 5 -> a.getAppointmentTime();
            case 6 -> a.getDurationMinutes();
            case 7 -> a.getAppointmentType();
            case 8 -> a.getStatus();
            case 9 -> a.getReasonForVisit();
            case 10 -> a.getNotes();
            case 11 -> a.getCreatedDate();
            case 12 -> a.getLastModified();
            default -> "";
        };
    }
}