package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {

    private final String appointmentId;
    private final String patientId;
    private final String clinicianId;
    private final String facilityId;
    private final LocalDate appointmentDate;
    private final LocalTime appointmentTime;
    private final int durationMinutes;
    private final String appointmentType;
    private final String status;
    private final String reasonForVisit;
    private final String notes;
    private final LocalDate createdDate;
    private final LocalDate lastModified;

    public Appointment(
            String appointmentId,
            String patientId,
            String clinicianId,
            String facilityId,
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            int durationMinutes,
            String appointmentType,
            String status,
            String reasonForVisit,
            String notes,
            LocalDate createdDate,
            LocalDate lastModified
    ) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.clinicianId = clinicianId;
        this.facilityId = facilityId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.durationMinutes = durationMinutes;
        this.appointmentType = appointmentType;
        this.status = status;
        this.reasonForVisit = reasonForVisit;
        this.notes = notes;
        this.createdDate = createdDate;
        this.lastModified = lastModified;
    }

    public String getAppointmentId() { return appointmentId; }
    public String getPatientId() { return patientId; }
    public String getClinicianId() { return clinicianId; }
    public String getFacilityId() { return facilityId; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public LocalTime getAppointmentTime() { return appointmentTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getAppointmentType() { return appointmentType; }
    public String getStatus() { return status; }
    public String getReasonForVisit() { return reasonForVisit; }
    public String getNotes() { return notes; }
    public LocalDate getCreatedDate() { return createdDate; }
    public LocalDate getLastModified() { return lastModified; }
}