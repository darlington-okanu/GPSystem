package service;

import model.Patient;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PatientService {

    private static final String DIR = "data";
    private static final String FILE_NAME = "patients.csv";
    private static final String RESOURCE_PATH = "data/patients.csv";

    private static final String HEADER =
            "patient_id,first_name,last_name,date_of_birth,nhs_number,gender,phone_number,email," +
            "address,postcode,emergency_contact_name,emergency_contact_phone,registration_date,gp_surgery_id";

    // =========================
    // File locations
    // =========================
    private Path externalFilePath() {
        String base = System.getProperty("user.dir");
        return Paths.get(base, DIR, FILE_NAME);
    }

    // =========================
    // CSV helpers
    // =========================
    private String[] splitCsv(String line) {
        return line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
    }

    private String unquote(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1);
        }
        return s.replace("\"\"", "\"").trim();
    }

    private String quoteIfNeeded(String s) {
        if (s == null) return "";
        String v = s.trim();
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            v = v.replace("\"", "\"\"");
            return "\"" + v + "\"";
        }
        return v;
    }

    private String stripBom(String s) {
        if (s != null && !s.isEmpty() && s.charAt(0) == '\uFEFF') return s.substring(1);
        return s;
    }

    private void ensureExternalFileExists() throws IOException {
        Path dirPath = Paths.get(System.getProperty("user.dir"), DIR);
        if (!Files.exists(dirPath)) Files.createDirectories(dirPath);

        Path filePath = externalFilePath();
        if (!Files.exists(filePath)) {
            Files.writeString(filePath, HEADER + System.lineSeparator(), StandardCharsets.UTF_8);
        } else {
            // ensure header is present
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            if (lines.isEmpty() || !stripBom(lines.get(0)).toLowerCase().startsWith("patient_id")) {
                lines.add(0, HEADER);
                Files.write(filePath, lines, StandardCharsets.UTF_8);
            }
        }
    }

    private String toCsvRow(Patient p) {
        // MUST match lecturer 14-column order
        return p.getId().trim() + "," +
                p.getFirstName().trim() + "," +
                p.getLastName().trim() + "," +
                p.getDateOfBirth().toString() + "," +
                p.getNhsNumber().trim() + "," +
                p.getGender().trim() + "," +
                p.getPhoneNumber().trim() + "," +
                p.getEmail().trim() + "," +
                quoteIfNeeded(p.getAddress()) + "," +
                p.getPostcode().trim() + "," +
                p.getEmergencyContactName().trim() + "," +
                p.getEmergencyContactPhone().trim() + "," +
                p.getRegistrationDate().toString() + "," +
                p.getGpSurgeryId().trim();
    }

    // =========================
    // LOAD (works with external file first)
    // =========================
    public List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();
        BufferedReader reader = null;
        String source = "";

        try {
            Path ext = externalFilePath();

            if (Files.exists(ext)) {
                reader = Files.newBufferedReader(ext, StandardCharsets.UTF_8);
                source = "external file -> " + ext.toAbsolutePath();
            } else {
                InputStream is = getClass().getClassLoader().getResourceAsStream(RESOURCE_PATH);
                if (is == null) {
                    System.out.println("ERROR: Cannot find patients.csv in external path OR classpath.");
                    System.out.println("Expected external: " + ext.toAbsolutePath());
                    return patients;
                }
                reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                source = "classpath resource -> " + RESOURCE_PATH;
            }

            String line;
            boolean first = true;

            while ((line = reader.readLine()) != null) {
                line = stripBom(line).trim();
                if (line.isEmpty()) continue;

                if (first || line.toLowerCase().startsWith("patient_id")) {
                    first = false;
                    continue;
                }

                String[] p = splitCsv(line);

                // Lecturer dataset: 14 columns
                if (p.length < 14) {
                    System.out.println("Skipping bad row (cols=" + p.length + "): " + line);
                    continue;
                }

                patients.add(new Patient(
                        p[0].trim(),
                        p[1].trim(),
                        p[2].trim(),
                        LocalDate.parse(p[3].trim()),
                        p[4].trim(),
                        p[5].trim(),
                        p[6].trim(),
                        p[7].trim(),
                        unquote(p[8]),
                        p[9].trim(),
                        p[10].trim(),
                        p[11].trim(),
                        LocalDate.parse(p[12].trim()),
                        p[13].trim()
                ));
            }

        } catch (Exception e) {
            System.out.println("Error loading patients: " + e.getMessage());
        } finally {
            try { if (reader != null) reader.close(); } catch (IOException ignored) {}
        }

        System.out.println("Patients loaded: " + patients.size() + " (" + source + ")");
        return patients;
    }

    // =========================
    // ADD
    // =========================
    public void addPatient(Patient patient) {
        try {
            ensureExternalFileExists();
            List<Patient> patients = loadPatients();

            // prevent duplicate IDs
            for (Patient p : patients) {
                if (p.getId().equalsIgnoreCase(patient.getId())) {
                    System.out.println("Add failed: Patient ID already exists -> " + patient.getId());
                    return;
                }
            }

            Path filePath = externalFilePath();
            Files.writeString(
                    filePath,
                    toCsvRow(patient) + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            System.out.println("Error adding patient: " + e.getMessage());
        }
    }

    // =========================
    // UPDATE (by ID)
    // =========================
    public void updatePatient(Patient updated) {
        try {
            ensureExternalFileExists();

            Path filePath = externalFilePath();
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

            List<String> out = new ArrayList<>();
            boolean replaced = false;

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line == null) continue;

                String trimmed = stripBom(line).trim();
                if (trimmed.isEmpty()) continue;

                if (i == 0 || trimmed.toLowerCase().startsWith("patient_id")) {
                    out.add(HEADER);
                    continue;
                }

                String[] p = splitCsv(trimmed);
                if (p.length < 1) continue;

                String id = p[0].trim();
                if (id.equalsIgnoreCase(updated.getId())) {
                    out.add(toCsvRow(updated));
                    replaced = true;
                } else {
                    out.add(line);
                }
            }

            if (!replaced) {
                System.out.println("Update warning: Patient not found -> " + updated.getId());
            }

            Files.write(filePath, out, StandardCharsets.UTF_8);

        } catch (IOException e) {
            System.out.println("Error updating patient: " + e.getMessage());
        }
    }

    // =========================
    // DELETE (by ID)
    // =========================
    public void deletePatientById(String patientId) {
        try {
            ensureExternalFileExists();

            Path filePath = externalFilePath();
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

            List<String> out = new ArrayList<>();
            out.add(HEADER);

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line == null) continue;

                String trimmed = stripBom(line).trim();
                if (trimmed.isEmpty()) continue;

                String[] p = splitCsv(trimmed);
                if (p.length < 1) continue;

                if (p[0].trim().equalsIgnoreCase(patientId)) {
                    continue; // skip = delete
                }

                out.add(line);
            }

            Files.write(filePath, out, StandardCharsets.UTF_8);

        } catch (IOException e) {
            System.out.println("Error deleting patient: " + e.getMessage());
        }
    }
}