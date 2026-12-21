package service;

import model.Referral;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReferralService {

    private static ReferralService instance;

    // External file: <project>/data/referrals.csv
    private static final String DIR = "data";
    private static final String FILE_NAME = "referrals.csv";

    // Lecturer (16-column) header
    private static final String HEADER =
            "referral_id,patient_id,referring_clinician_id,referred_to_clinician_id," +
            "referring_facility_id,referred_to_facility_id,referral_date,urgency_level," +
            "referral_reason,clinical_summary,requested_investigations,status," +
            "appointment_id,notes,created_date,last_updated";

    private ReferralService() {}

    public static ReferralService getInstance() {
        if (instance == null) instance = new ReferralService();
        return instance;
    }

    // ---------------- PATH ----------------

    private Path externalFilePath() {
        String base = System.getProperty("user.dir");
        return Paths.get(base, DIR, FILE_NAME);
    }

    /**
     * Ensure <project>/data/referrals.csv exists and contains the lecturer header.
     * Never overwrites existing data.
     */
    private Path ensureExternalFileExists() throws IOException {
        Path filePath = externalFilePath();
        Path dirPath = filePath.getParent();

        if (dirPath != null && !Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        // Create file with header if missing
        if (!Files.exists(filePath)) {
            Files.writeString(filePath, HEADER + System.lineSeparator(), StandardCharsets.UTF_8);
            return filePath;
        }

        // Ensure header exists (only if missing)
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !stripBom(lines.get(0)).trim().toLowerCase().startsWith("referral_id")) {
            lines.add(0, HEADER);
            Files.write(filePath, lines, StandardCharsets.UTF_8);
        }

        return filePath;
    }

    // ---------------- CSV HELPERS ----------------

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

    private String stripBom(String s) {
        if (s != null && !s.isEmpty() && s.charAt(0) == '\uFEFF') return s.substring(1);
        return s;
    }

    private String quoteIfNeeded(String s) {
        if (s == null) return "";
        String v = s.replace("\"", "\"\"");
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v + "\"";
        }
        return v;
    }

    private String safe(String s) { return s == null ? "" : s.trim(); }
    private String safeDate(LocalDate d) { return d == null ? "" : d.toString(); }

    // Convert Referral -> 16-column row (lecturer order)
    private String toCsvRow(Referral r) {
        return safe(r.getReferralId()) + "," +
                safe(r.getPatientId()) + "," +
                safe(r.getReferringClinicianId()) + "," +
                safe(r.getReferredToClinicianId()) + "," +
                safe(r.getReferringFacilityId()) + "," +
                safe(r.getReferredToFacilityId()) + "," +
                safeDate(r.getReferralDate()) + "," +
                safe(r.getUrgencyLevel()) + "," +
                quoteIfNeeded(r.getReferralReason()) + "," +
                quoteIfNeeded(r.getClinicalSummary()) + "," +
                quoteIfNeeded(r.getRequestedInvestigations()) + "," +
                safe(r.getStatus()) + "," +
                safe(r.getAppointmentId()) + "," +
                quoteIfNeeded(r.getNotes()) + "," +
                safeDate(r.getCreatedDate()) + "," +
                safeDate(r.getLastUpdated());
    }

    private LocalDate parseDateSafe(String s) {
        s = (s == null) ? "" : s.trim();
        if (s.isEmpty()) return null;
        return LocalDate.parse(s);
    }

    // ---------------- LOAD ----------------

    public List<Referral> loadReferrals() {
        Path ext = externalFilePath();
        System.out.println("ReferralService is reading from: " + ext.toAbsolutePath());
        System.out.println("File exists = " + Files.exists(ext)
                + ", size = " + (Files.exists(ext) ? ext.toFile().length() : -1));

        List<Referral> referrals = new ArrayList<>();
        String source = "";

        try {
            Path filePath = ensureExternalFileExists();
            source = "external file -> " + filePath.toAbsolutePath();

            try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = stripBom(line).trim();

                    if (line.isEmpty()) continue;
                    if (line.toLowerCase().startsWith("referral_id")) continue;

                    String[] p = splitCsv(line);

                    if (p.length < 16) {
                        System.out.println("Skipping bad referral row (cols=" + p.length + "): " + line);
                        continue;
                    }

                    referrals.add(new Referral(
                            unquote(p[0]).trim(),              // referral_id
                            unquote(p[1]).trim(),              // patient_id
                            unquote(p[2]).trim(),              // referring_clinician_id
                            unquote(p[3]).trim(),              // referred_to_clinician_id
                            unquote(p[4]).trim(),              // referring_facility_id
                            unquote(p[5]).trim(),              // referred_to_facility_id
                            LocalDate.parse(p[6].trim()),       // referral_date
                            unquote(p[7]).trim(),              // urgency_level
                            unquote(p[8]),                     // referral_reason (can contain commas)
                            unquote(p[9]),                     // clinical_summary
                            unquote(p[10]),                    // requested_investigations
                            unquote(p[11]).trim(),             // status
                            unquote(p[12]).trim(),             // appointment_id
                            unquote(p[13]),                    // notes
                            LocalDate.parse(p[14].trim()),      // created_date
                            LocalDate.parse(p[15].trim())       // last_updated
                    ));
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading referrals: " + e.getMessage());
        }

        System.out.println("Referrals loaded: " + referrals.size() + " (" + source + ")");
        return referrals;
    }

    // ---------------- SAVE (external only) ----------------

    public void saveReferral(Referral referral) {
        try {
            Path filePath = ensureExternalFileExists();
            Files.writeString(
                    filePath,
                    toCsvRow(referral) + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Error saving referral: " + e.getMessage());
        }
    }

    // ---------------- DELETE (external only) ----------------

    public void deleteReferralById(String referralId) {
        try {
            Path filePath = ensureExternalFileExists();
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

            List<String> out = new ArrayList<>();
            out.add(HEADER);

            boolean deleted = false;

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line == null) continue;

                String trimmed = stripBom(line).trim();
                if (trimmed.isEmpty()) continue;

                // Skip any repeated header lines inside the file
                if (trimmed.toLowerCase().startsWith("referral_id")) continue;

                String[] p = splitCsv(trimmed);
                if (p.length < 1) continue;

                String id = unquote(p[0]).trim();

                if (id.equals(referralId)) {
                    deleted = true; // delete this row
                    continue;
                }

                out.add(trimmed);
            }

            Files.write(filePath, out, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);

            System.out.println(deleted
                    ? "Deleted referral: " + referralId
                    : "Referral not found (nothing deleted): " + referralId);

        } catch (IOException e) {
            System.out.println("Error deleting referral: " + e.getMessage());
        }
    }
}