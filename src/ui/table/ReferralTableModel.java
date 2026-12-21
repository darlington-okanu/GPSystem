package ui.table;

import model.Referral;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class ReferralTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Referral ID",
            "Patient ID",
            "Referring Clinician ID",
            "Referred To Clinician ID",
            "Referral Date",
            "Urgency",
            "Status",
            "Reason",
            "Notes"
    };

    private List<Referral> referrals;

    public ReferralTableModel(List<Referral> referrals) {
        this.referrals = referrals;
    }

    public void setReferrals(List<Referral> referrals) {
        this.referrals = referrals;
        fireTableDataChanged();
    }

    // ✅ Useful for Delete Selected / View Selected later
    public Referral getReferralAt(int rowIndex) {
        if (referrals == null || rowIndex < 0 || rowIndex >= referrals.size()) return null;
        return referrals.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return referrals == null ? 0 : referrals.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length; // 9 columns
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    // ✅ Explicit read-only
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (referrals == null || rowIndex < 0 || rowIndex >= referrals.size()) return "";

        Referral r = referrals.get(rowIndex);
        if (r == null) return "";

        return switch (columnIndex) {
            case 0 -> safe(r.getReferralId());
            case 1 -> safe(r.getPatientId());
            case 2 -> safe(r.getReferringClinicianId());
            case 3 -> safe(r.getReferredToClinicianId());
            case 4 -> r.getReferralDate() == null ? "" : r.getReferralDate();
            case 5 -> safe(r.getUrgencyLevel());
            case 6 -> safe(r.getStatus());
            case 7 -> safe(r.getReferralReason());
            case 8 -> safe(r.getNotes());
            default -> "";
        };
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}