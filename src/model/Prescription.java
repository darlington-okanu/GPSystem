package model;

import java.time.LocalDate;

public class Prescription {

    private final String prescriptionId;
    private final String patientId;
    private final String clinicianId;
    private final String appointmentId;      // can be empty
    private final LocalDate prescriptionDate;
    private final String medicationName;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final String quantity;
    private final String instructions;
    private final String pharmacyName;
    private final String status;
    private final LocalDate issueDate;
    private final LocalDate collectionDate;  // can be null

    public Prescription(
            String prescriptionId,
            String patientId,
            String clinicianId,
            String appointmentId,
            LocalDate prescriptionDate,
            String medicationName,
            String dosage,
            String frequency,
            int durationDays,
            String quantity,
            String instructions,
            String pharmacyName,
            String status,
            LocalDate issueDate,
            LocalDate collectionDate
    ) {
        this.prescriptionId = prescriptionId;
        this.patientId = patientId;
        this.clinicianId = clinicianId;
        this.appointmentId = appointmentId;
        this.prescriptionDate = prescriptionDate;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.quantity = quantity;
        this.instructions = instructions;
        this.pharmacyName = pharmacyName;
        this.status = status;
        this.issueDate = issueDate;
        this.collectionDate = collectionDate;
    }

    public String getPrescriptionId() { return prescriptionId; }
    public String getPatientId() { return patientId; }
    public String getClinicianId() { return clinicianId; }
    public String getAppointmentId() { return appointmentId; }
    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public String getMedicationName() { return medicationName; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public int getDurationDays() { return durationDays; }
    public String getQuantity() { return quantity; }
    public String getInstructions() { return instructions; }
    public String getPharmacyName() { return pharmacyName; }
    public String getStatus() { return status; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getCollectionDate() { return collectionDate; }

    // 15-column output in lecturer order
    public String toCsvRow() {
        return safe(prescriptionId) + "," +
                safe(patientId) + "," +
                safe(clinicianId) + "," +
                safe(appointmentId) + "," +
                safeDate(prescriptionDate) + "," +
                csv(medicationName) + "," +
                csv(dosage) + "," +
                csv(frequency) + "," +
                durationDays + "," +
                csv(quantity) + "," +
                csv(instructions) + "," +
                csv(pharmacyName) + "," +
                safe(status) + "," +
                safeDate(issueDate) + "," +
                safeDate(collectionDate);
    }

    private static String safe(String s) { return s == null ? "" : s.trim(); }
    private static String safeDate(LocalDate d) { return d == null ? "" : d.toString(); }

    private static String csv(String s) {
        if (s == null) return "";
        String t = s.trim().replace("\"", "\"\"");
        if (t.contains(",") || t.contains("\"") || t.contains("\n") || t.contains("\r")) {
            return "\"" + t + "\"";
        }
        return t;
    }
}