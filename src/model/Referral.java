package model;

import java.time.LocalDate;

public class Referral {

    private String referralId;
    private String patientId;
    private String referringClinicianId;
    private String referredToClinicianId;
    private String referringFacilityId;
    private String referredToFacilityId;
    private LocalDate referralDate;
    private String urgencyLevel;
    private String referralReason;
    private String clinicalSummary;
    private String requestedInvestigations;
    private String status;
    private String appointmentId;
    private String notes;
    private LocalDate createdDate;
    private LocalDate lastUpdated;

    // ✅ Constructor used when loading from file (16 columns)
    public Referral(
            String referralId,
            String patientId,
            String referringClinicianId,
            String referredToClinicianId,
            String referringFacilityId,
            String referredToFacilityId,
            LocalDate referralDate,
            String urgencyLevel,
            String referralReason,
            String clinicalSummary,
            String requestedInvestigations,
            String status,
            String appointmentId,
            String notes,
            LocalDate createdDate,
            LocalDate lastUpdated
    ) {
        this.referralId = referralId;
        this.patientId = patientId;
        this.referringClinicianId = referringClinicianId;
        this.referredToClinicianId = referredToClinicianId;
        this.referringFacilityId = referringFacilityId;
        this.referredToFacilityId = referredToFacilityId;
        this.referralDate = referralDate;
        this.urgencyLevel = urgencyLevel;
        this.referralReason = referralReason;
        this.clinicalSummary = clinicalSummary;
        this.requestedInvestigations = requestedInvestigations;
        this.status = status;
        this.appointmentId = appointmentId;
        this.notes = notes;
        this.createdDate = createdDate;
        this.lastUpdated = lastUpdated;
    }

    // ✅ Constructor for creating NEW referrals in GPFrame (fills sensible defaults)
    public Referral(String patientId,
                    String referringClinicianId,
                    String referredToClinicianId,
                    String referralReason,
                    String notes) {

        this.referralId = "R" + System.currentTimeMillis(); // OK for coursework
        this.patientId = patientId;
        this.referringClinicianId = referringClinicianId;
        this.referredToClinicianId = referredToClinicianId;

        this.referringFacilityId = "";
        this.referredToFacilityId = "";
        this.referralDate = LocalDate.now();
        this.urgencyLevel = "Routine";
        this.referralReason = referralReason;
        this.clinicalSummary = "";
        this.requestedInvestigations = "";
        this.status = "New";
        this.appointmentId = "";
        this.notes = notes;

        this.createdDate = LocalDate.now();
        this.lastUpdated = LocalDate.now();
    }

    // =========================
    // Getters
    // =========================
    public String getReferralId() { return referralId; }
    public String getPatientId() { return patientId; }
    public String getReferringClinicianId() { return referringClinicianId; }
    public String getReferredToClinicianId() { return referredToClinicianId; }
    public String getReferringFacilityId() { return referringFacilityId; }
    public String getReferredToFacilityId() { return referredToFacilityId; }
    public LocalDate getReferralDate() { return referralDate; }
    public String getUrgencyLevel() { return urgencyLevel; }
    public String getReferralReason() { return referralReason; }
    public String getClinicalSummary() { return clinicalSummary; }
    public String getRequestedInvestigations() { return requestedInvestigations; }
    public String getStatus() { return status; }
    public String getAppointmentId() { return appointmentId; }
    public String getNotes() { return notes; }
    public LocalDate getCreatedDate() { return createdDate; }
    public LocalDate getLastUpdated() { return lastUpdated; }

    // =========================
    // ✅ CSV output (16 columns in lecturer order)
    // =========================
    public String toCsvRow() {
        return safe(referralId) + "," +
                safe(patientId) + "," +
                safe(referringClinicianId) + "," +
                safe(referredToClinicianId) + "," +
                safe(referringFacilityId) + "," +
                safe(referredToFacilityId) + "," +
                safeDate(referralDate) + "," +
                safe(urgencyLevel) + "," +
                csv(referralReason) + "," +
                csv(clinicalSummary) + "," +
                csv(requestedInvestigations) + "," +
                safe(status) + "," +
                safe(appointmentId) + "," +
                csv(notes) + "," +
                safeDate(createdDate) + "," +
                safeDate(lastUpdated);
    }

    // Keep toString() for debugging (NOT for CSV)
    @Override
    public String toString() {
        return "Referral{" +
                "referralId='" + referralId + '\'' +
                ", patientId='" + patientId + '\'' +
                ", referringClinicianId='" + referringClinicianId + '\'' +
                ", referredToClinicianId='" + referredToClinicianId + '\'' +
                ", referralDate=" + referralDate +
                ", urgencyLevel='" + urgencyLevel + '\'' +
                ", status='" + status + '\'' +
                '}';
    }

    // --- Helpers ---
    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private String safeDate(LocalDate d) {
        return d == null ? "" : d.toString();
    }

    private String csv(String s) {
        if (s == null) return "";
        String t = s.trim().replace("\"", "\"\"");
        if (t.contains(",") || t.contains("\"") || t.contains("\n") || t.contains("\r")) {
            return "\"" + t + "\"";
        }
        return t;
    }
}