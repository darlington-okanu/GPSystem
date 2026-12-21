package model;

import java.time.LocalDate;
import java.time.Period;

public class Patient {

    private final String id;
    private final String firstName;
    private final String lastName;
    private final LocalDate dateOfBirth;
    private final String nhsNumber;
    private final String gender;
    private final String phoneNumber;
    private final String email;
    private final String address;
    private final String postcode;
    private final String emergencyContactName;
    private final String emergencyContactPhone;
    private final LocalDate registrationDate;
    private final String gpSurgeryId;

    public Patient(String id,
                   String firstName,
                   String lastName,
                   LocalDate dateOfBirth,
                   String nhsNumber,
                   String gender,
                   String phoneNumber,
                   String email,
                   String address,
                   String postcode,
                   String emergencyContactName,
                   String emergencyContactPhone,
                   LocalDate registrationDate,
                   String gpSurgeryId) {

        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.nhsNumber = nhsNumber;
        this.gender = gender;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.postcode = postcode;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactPhone = emergencyContactPhone;
        this.registrationDate = registrationDate;
        this.gpSurgeryId = gpSurgeryId;
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getNhsNumber() { return nhsNumber; }
    public String getGender() { return gender; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getPostcode() { return postcode; }
    public String getEmergencyContactName() { return emergencyContactName; }
    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public String getGpSurgeryId() { return gpSurgeryId; }

    public int getAge() {
        if (dateOfBirth == null) return 0;
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    // ✅ Writes a lecturer-format 14-column CSV row (address safely quoted)
    public String toCsvRow() {
        return safe(id) + "," +
                safe(firstName) + "," +
                safe(lastName) + "," +
                (dateOfBirth == null ? "" : dateOfBirth) + "," +
                safe(nhsNumber) + "," +
                safe(gender) + "," +
                safe(phoneNumber) + "," +
                safe(email) + "," +
                quoteIfNeeded(address) + "," +
                safe(postcode) + "," +
                safe(emergencyContactName) + "," +
                safe(emergencyContactPhone) + "," +
                (registrationDate == null ? "" : registrationDate) + "," +
                safe(gpSurgeryId);
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private static String quoteIfNeeded(String s) {
        if (s == null) return "";
        String out = s.replace("\"", "\"\"");
        if (out.contains(",") || out.contains("\"") || out.contains("\n")) {
            return "\"" + out + "\"";
        }
        return out.trim();
    }
}