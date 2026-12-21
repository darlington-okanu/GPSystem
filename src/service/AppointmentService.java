package service;

import model.Appointment;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentService {

    private static final String DIR = "data";
    private static final String FILE_NAME = "appointments.csv";

    private static final String HEADER =
            "appointment_id,patient_id,clinician_id,facility_id,appointment_date,appointment_time," +
            "duration_minutes,appointment_type,status,reason_for_visit,notes,created_date,last_modified";

    private Path externalFilePath() {
        return Paths.get(System.getProperty("user.dir"), DIR, FILE_NAME);
    }

    private String stripBom(String s) {
        if (s != null && !s.isEmpty() && s.charAt(0) == '\uFEFF') return s.substring(1);
        return s;
    }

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

        if (!Files.exists(filePath)) {
            Files.writeString(filePath, HEADER + System.lineSeparator(), StandardCharsets.UTF_8);
            return;
        }

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !stripBom(lines.get(0)).trim().toLowerCase().startsWith("appointment_id")) {
            lines.add(0, HEADER);
            Files.write(filePath, lines, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        }
    }

    public List<Appointment> loadAppointments() {
        List<Appointment> out = new ArrayList<>();
        String source = "";

        try {
            ensureExternalFileExists();
            Path filePath = externalFilePath();
            source = "external file -> " + filePath.toAbsolutePath();

            try (BufferedReader br = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                String line;
                boolean first = true;

                while ((line = br.readLine()) != null) {
                    line = stripBom(line).trim();
                    if (line.isEmpty()) continue;

                    if (first || line.toLowerCase().startsWith("appointment_id")) {
                        first = false;
                        continue;
                    }

                    String[] p = splitCsv(line);
                    if (p.length < 13) {
                        System.out.println("Skipping bad appointment row (cols=" + p.length + "): " + line);
                        continue;
                    }

                    out.add(new Appointment(
                            p[0].trim(),
                            p[1].trim(),
                            p[2].trim(),
                            p[3].trim(),
                            LocalDate.parse(p[4].trim()),
                            LocalTime.parse(p[5].trim()),
                            Integer.parseInt(p[6].trim()),
                            p[7].trim(),
                            p[8].trim(),
                            unquote(p[9]),
                            unquote(p[10]),
                            LocalDate.parse(p[11].trim()),
                            LocalDate.parse(p[12].trim())
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading appointments: " + e.getMessage());
        }

        System.out.println("Appointments loaded: " + out.size() + " (" + source + ")");
        return out;
    }

    // ✅ DELETE (external file only)
    public void deleteAppointmentById(String appointmentId) {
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
                if (trimmed.toLowerCase().startsWith("appointment_id")) continue;

                String[] p = splitCsv(trimmed);
                if (p.length >= 1 && p[0].trim().equals(appointmentId)) {
                    continue; // skip = delete
                }
                out.add(line);
            }

            Files.write(filePath, out, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);

        } catch (IOException e) {
            System.out.println("Error deleting appointment: " + e.getMessage());
        }
    }
}