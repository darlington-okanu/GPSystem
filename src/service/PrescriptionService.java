package service;

import model.Prescription;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionService {

    private static final String DIR = "data";
    private static final String FILE_NAME = "prescriptions.csv";

    private static final String HEADER =
            "prescription_id,patient_id,clinician_id,appointment_id,prescription_date," +
            "medication_name,dosage,frequency,duration_days,quantity,instructions," +
            "pharmacy_name,status,issue_date,collection_date";

    private Path externalFilePath() {
        return Paths.get(System.getProperty("user.dir"), DIR, FILE_NAME);
    }

    private String stripBom(String s) {
        if (s != null && !s.isEmpty() && s.charAt(0) == '\uFEFF') return s.substring(1);
        return s;
    }

    // Supports commas inside quotes, keeps empty cells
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

    private void ensureExternalFileExists() throws IOException {
        Path filePath = externalFilePath();
        Path dir = filePath.getParent();

        if (dir != null && !Files.exists(dir)) Files.createDirectories(dir);

        // create with header if missing
        if (!Files.exists(filePath)) {
            Files.writeString(filePath, HEADER + System.lineSeparator(), StandardCharsets.UTF_8);
            return;
        }

        // ensure header exists (only if missing)
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !stripBom(lines.get(0)).trim().toLowerCase().startsWith("prescription_id")) {
            List<String> out = new ArrayList<>();
            out.add(HEADER);
            out.addAll(lines);
            Files.write(filePath, out, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        }
    }

    public List<Prescription> loadPrescriptions() {
        List<Prescription> out = new ArrayList<>();
        String source = "";

        try {
            ensureExternalFileExists();
            Path filePath = externalFilePath();
            source = "external file -> " + filePath.toAbsolutePath();

            try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                String line;
                boolean first = true;

                while ((line = reader.readLine()) != null) {
                    line = stripBom(line).trim();
                    if (line.isEmpty()) continue;

                    // skip header
                    if (first || line.toLowerCase().startsWith("prescription_id")) {
                        first = false;
                        continue;
                    }

                    String[] p = splitCsv(line);
                    if (p.length < 15) {
                        System.out.println("Skipping bad prescription row (cols=" + p.length + "): " + line);
                        continue;
                    }

                    String appointmentId = p[3].trim(); // can be empty
                    String collectionDateStr = p[14].trim(); // can be empty

                    out.add(new Prescription(
                            p[0].trim(),
                            p[1].trim(),
                            p[2].trim(),
                            appointmentId,
                            LocalDate.parse(p[4].trim()),
                            unquote(p[5]),
                            unquote(p[6]),
                            unquote(p[7]),
                            Integer.parseInt(p[8].trim()),
                            unquote(p[9]),
                            unquote(p[10]),
                            unquote(p[11]),
                            p[12].trim(),
                            LocalDate.parse(p[13].trim()),
                            collectionDateStr.isEmpty() ? null : LocalDate.parse(collectionDateStr)
                    ));
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading prescriptions: " + e.getMessage());
        }

        System.out.println("Prescriptions loaded: " + out.size() + " (" + source + ")");
        return out;
    }

    public void addPrescription(Prescription p) {
        try {
            ensureExternalFileExists();
            Path filePath = externalFilePath();
            Files.writeString(
                    filePath,
                    p.toCsvRow() + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Error adding prescription: " + e.getMessage());
        }
    }

    // ✅ DELETE (external file only)
    public void deletePrescriptionById(String prescriptionId) {
        try {
            ensureExternalFileExists();
            Path filePath = externalFilePath();
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

            List<String> out = new ArrayList<>();
            out.add(HEADER);

            for (String line : lines) {
                if (line == null) continue;

                String trimmed = stripBom(line).trim();
                if (trimmed.isEmpty()) continue;
                if (trimmed.toLowerCase().startsWith("prescription_id")) continue;

                String[] p = splitCsv(trimmed);
                if (p.length >= 1 && p[0].trim().equals(prescriptionId)) {
                    continue; // delete this row
                }

                out.add(line);
            }

            Files.write(filePath, out, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);

        } catch (IOException e) {
            System.out.println("Error deleting prescription: " + e.getMessage());
        }
    }
}